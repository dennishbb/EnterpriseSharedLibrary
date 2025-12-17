def call(Closure body) {
  def cfg = [:]
  body.resolveStrategy = Closure.DELEGATE_FIRST
  body.delegate = cfg
  body()

  def image = cfg.image ?: error("dockerBuildPushImage: image is required")
  def tag = cfg.tag ?: "latest"
  def publish = (cfg.publish == null) ? true : cfg.publish
  def buildEnv = cfg.build_environment ?: "default"

  def contextDir = cfg.context ?: "."
  def dockerfile = cfg.dockerfile ?: "Dockerfile"
  def credsId = cfg.credentialsId ?: (cfg.credsId ?: null)

  // Backward-compatible default registry behavior
  def defaultRegistry = (buildEnv == 'hydra_app')
    ? "registry.internal/hydra"
    : "registry.internal/default"

  def registry = cfg.registry ?: defaultRegistry

  // Normalize registry for docker login (must be host-ish, no scheme, no trailing slash)
  def loginRegistry = registry
    .replaceFirst(/^https?:\/\//, "")
    .replaceAll(/\/+$/, "")

  // Construct image ref. For docker.io: docker.io/<user>/<repo>:tag
  def imageRef = "${loginRegistry}/${image}:${tag}"

  echo "[EnterpriseSharedLibrary] dockerBuildPushImage"
  echo "  image=${image}"
  echo "  tag=${tag}"
  echo "  publish=${publish}"
  echo "  build_environment=${buildEnv}"
  echo "  registry=${registry}"
  echo "  loginRegistry=${loginRegistry}"
  echo "  dockerfile=${dockerfile}"
  echo "  context=${contextDir}"

  // Build
  sh """
    set -eux
    docker build -f ${dockerfile} -t ${imageRef} ${contextDir}
  """

  // Push (optional)
  if (publish) {
    if (credsId) {
      withCredentials([usernamePassword(
        credentialsId: credsId,
        usernameVariable: 'REG_USER',
        passwordVariable: 'REG_PASS'
      )]) {
        sh """
          set -eux
          echo "\$REG_PASS" | docker login ${loginRegistry} -u "\$REG_USER" --password-stdin
          docker push ${imageRef}
          docker logout ${loginRegistry} || true
        """
      }
    } else {
      // Assume agent already logged in
      sh """
        set -eux
        docker push ${imageRef}
      """
    }
  } else {
    echo "[EnterpriseSharedLibrary] publish=false, skipping docker push"
  }

  // Try to get digest. RepoDigests is most reliable after push.
  def digest = sh(
    script: """
      set -e
      docker inspect --format='{{index .RepoDigests 0}}' ${imageRef} 2>/dev/null || true
    """,
    returnStdout: true
  ).trim()

  if (digest) {
    env.IMAGE_WITH_SHA = digest
  } else {
    env.IMAGE_WITH_SHA = "${imageRef}@sha256:UNKNOWN"
  }

  return [
    image: image,
    tag: tag,
    imageRef: imageRef,
    published: publish,
    build_environment: buildEnv,
    imageWithSha: env.IMAGE_WITH_SHA
  ]
}
