def call(Closure body) {
  def cfg = [:]
  body.resolveStrategy = Closure.DELEGATE_FIRST
  body.delegate = cfg
  body()

  def image = cfg.image ?: error("dockerBuildPushImage: image is required")
  def tag = cfg.tag ?: "latest"
  def publish = (cfg.publish == null) ? true : cfg.publish
  def buildEnv = cfg.build_environment ?: "default"

  def registry = (buildEnv == 'hydra_app')
    ? "registry.internal/hydra"
    : "registry.internal/default"

  def imageRef = "${registry}/${image}:${tag}"

  echo "[EnterpriseSharedLibrary] dockerBuildPushImage"
  echo "  image=${image}"
  echo "  tag=${tag}"
  echo "  publish=${publish}"
  echo "  build_environment=${buildEnv}"

  // Optional real build (safe if Docker exists)
  sh """
    set -eux
    docker build -t ${imageRef} . || true
    if ${publish}; then
      docker push ${imageRef} || true
    fi
  """

  env.IMAGE_WITH_SHA = "${imageRef}@sha256:SIMULATEDDIGEST"

  return [
    image: image,
    tag: tag,
    imageRef: imageRef,
    published: publish,
    imageWithSha: env.IMAGE_WITH_SHA
  ]
}
