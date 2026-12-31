# Blog avatar storage

`CdkStack` defines a private, versioned bucket with a CloudFormation-generated name. If deployed, use the `AvatarBucketName` stack output as the value of `AVATAR_S3_BUCKET`. The stack does not import an existing bucket or switch the application's configuration.

The bucket is retained on stack deletion or bucket replacement. Its lifecycle rule expires only noncurrent versions under `avatars/` after 30 days. The customer-managed policy permits getting, putting, and deleting objects under that prefix; it grants no access until attached to an identity.

## Useful commands

* `npm run build`   type-check the project
* `npm run watch`   watch for changes and type-check
* `npm run test`    perform the jest unit tests
* `npx cdk deploy`  deploy this stack to your default AWS account/region
* `npx cdk diff`    compare deployed stack with current state
* `npx cdk synth`   emits the synthesized CloudFormation template
