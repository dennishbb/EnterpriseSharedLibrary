# EnterpriseSharedLibrary (Mock)

This is a **mock Jenkins Shared Library** that simulates an enterprise CI/CD
platform.

## Provided Steps

- `dockerBuildPushImage { ... }`
- `uploadHelmValues { ... }`
- `utils.sendFeedbackToXLR(...)`

## Usage

```groovy
@Library('EnterpriseSharedLibrary') _

def utils = new org.acme.Utils(this)

node {
  dockerBuildPushImage {
    image = "demo"
    tag = "latest"
    publish = false
    build_environment = "hydra_app"
  }
}

