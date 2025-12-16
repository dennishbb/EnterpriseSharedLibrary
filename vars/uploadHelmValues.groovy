def call(Closure body) {
  def cfg = [:]
  body.resolveStrategy = Closure.DELEGATE_FIRST
  body.delegate = cfg
  body()

  def valuesLoc = cfg.values_location ?: "helm"
  def registry  = cfg.registry ?: "raw-registry"
  def groupId   = cfg.groupId ?: "default"
  def version   = cfg.version ?: "0.0.0"
  def redeploy  = (cfg.redeploy == null) ? false : cfg.redeploy

  echo "[EnterpriseSharedLibrary] uploadHelmValues"
  echo "  values_location=${valuesLoc}"
  echo "  registry=${registry}"
  echo "  groupId=${groupId}"
  echo "  version=${version}"
  echo "  redeploy=${redeploy}"

  sh """
    set -eux
    test -d ${valuesLoc} || echo "WARNING: ${valuesLoc} not found"
    ls -la ${valuesLoc} || true
  """

  return [
    "artifact://${registry}/${groupId}/values/${version}/values.yaml",
    "artifact://${registry}/${groupId}/values/${version}/metadata.json"
  ]
}
