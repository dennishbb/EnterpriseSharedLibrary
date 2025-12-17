package org.acme

class Utils implements Serializable {
  def steps

  Utils(steps) {
    this.steps = steps
  }

  def sendFeedbackToXLR(String releaseId, String imageWithSha, def valueArtifactUrls) {
    steps.echo "[EnterpriseSharedLibrary] sendFeedbackToXLR"
    steps.echo "  releaseId=${releaseId}"
    steps.echo "  imageWithSha=${imageWithSha}"
    steps.echo "  valueArtifactUrls=${valueArtifactUrls}"

    steps.sh """
      set -eux
      echo "SIMULATED XLR FEEDBACK"
      echo "releaseId=${releaseId}"
      echo "image=${imageWithSha}"
      echo "values=${valueArtifactUrls}"
    """
  }
}
