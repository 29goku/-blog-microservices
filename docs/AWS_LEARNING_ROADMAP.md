# Learn AWS by building this blog

**Goal:** write the Java, SQL, TypeScript infrastructure, and deployment workflow needed to run this blog on AWS. Each phase ships something you can use. No test suites, mocks, or test files are assignments in this track; the **try it** line is a quick way to see your code working.

## Resume here

**Current: Java + DynamoDB — a reader’s bookmark list.** The avatar lessons are closed. Teach a new product feature, with the learner writing Java and using the AWS console for resources. CDK is not part of this lab.

- [x] Define `avatarKey(id, ext)` on `UserService` and use it for upload, deletion, and download. The module compiled after this change.
- [x] Upload the new picture before deleting other extensions. Verified in `UserService.storeAvatar`: `putObject` comes before the delete loop.
- [x] `UserController.getAvatar` now reads and returns the bytes inside try-with-resources; `mvn -pl user-service -am compile -q` succeeded.
- [x] Verified by inspection: `UserService.storeAvatar` now sets `.contentType(file.getContentType())` on the S3 upload request.
- [x] Verified by inspection: `S3Config` has `@Configuration` and its `@Bean` method returns `S3Client.create()`.
- [x] Verified by inspection: `UserService` receives `S3Client` in its constructor and assigns it to the final field; the service no longer creates its own client.
- [x] Verified by inspection: `UserService` references only `${app.avatar.s3-bucket}`; `application.yml` supplies the environment variable and fallback.
- [x] Verified by inspection: `User.avatarObjectKey` is a private `String` mapped to `avatar_object_key`; `avatarUrl` is still present.
- [x] Reviewed the SQL: it adds nullable `avatar_object_key TEXT` to `users` with no default. Sandbox application is not verified. `getAvatarObjectKey()` returns the field and the setter assigns it, but also returns its input.
- [x] Verified by inspection: `setAvatarObjectKey` now returns `void` and assigns the field.
- [x] Verified by inspection: `getAvatarPath` uses the stored object key when present and retains the avatar URL check and extension loop for older profiles.
- [x] Verified by inspection: `newAvatarKey` calls `UUID.randomUUID()` per invocation and returns `avatars/{id}/{UUID}.{ext}`. The legacy helper remains intact.
- [x] Verified by inspection: `storeAvatar` generates one new key, uploads to it, assigns the same key before the repository save, keeps the profile URL stable, and no longer deletes old objects during upload.
- [x] Verified by inspection: `storeAvatar` captures `previousAvatarKey` immediately after loading the user, before the new upload or key assignment.
- [x] Step 13b verified by inspection: after `save`, the guard compares `previousAvatarKey` with the new key already assigned to `user`; only the old key is deleted, and an SDK cleanup failure is logged without a second lookup.
- [x] Step 13c verified by inspection: `storeAvatar` captures `hadLegacyAvatar` from the original URL and key before either is changed.
- [x] Step 13d verified by inspection: after save, legacy cleanup and stored-key cleanup are sibling branches. First uploads skip both; all paths reach the same success return unless an unhandled error occurs.
- [x] Step 14a verified by inspection: `storeAvatar` generates `key` once before the upload `try` and uses the same value for S3 and the user entity.
- [x] Step 14b verified by inspection: the save block catches `RuntimeException`, logs the user ID and key, and rethrows before cleanup.
- [x] Reviewed `infra/aws/iam/avatar-access.json` by inspection: the allow statement lists PutObject, GetObject and DeleteObject only on `arn:aws:s3:::your-bucket-name/avatars/*`.
- [x] The learner shared a successful `GetCallerIdentity` result for the project IAM user. Authentication succeeded; this does not establish permission to run the simulator.
- [x] **IAM simulation:** learner shared per-resource results for `s3:GetObject`: `avatars/7/photo.png` → `allowed`; `backups/data.sql` → `implicitDeny`. This verifies the custom policy in isolation, not live access or policy attachment.
- [x] Optional CDK implementation complete and verified locally: private versioned bucket, 30-day noncurrent expiry under `avatars/`, explicit retention, an unattached bucket-scoped avatar policy, and `AvatarBucketName` output. TypeScript and offline synth passed. Live deployment and app cutover were skipped by choice; the current bucket remains in use.
- [x] Console IAM: the project IAM user has `blog-avatars-s3-access`, `s3-get-avatar`, and AWS-managed `AdministratorAccess`. Per-key policy simulation verified `avatars/` allowed and an outside key denied in the custom policy alone.
- [x] Java avatar implementation reviewed: Spring creates `S3Client`, uploads unique keys under `avatars/{id}/{uuid}.{ext}`, stores the key on `User`, reads the stored key first, retains legacy flat-key fallback, and limits upload size/types.
- [x] Reviewed the DynamoDB SDK dependency and the `BookmarkRepository` constructor. No `save` method yet. Learner's console showed `Bookmarks` creating in `us-east-1` with a String `userId` partition key and no sort key.
- [x] Learner's console showed `Bookmarks` active in `us-east-1`; keep its String `userId` partition key and no sort key. Model one item per reader with a `postIds` Number Set for this small lab.
- [x] Verified by inspection: `UserService.bookmarkPost(userId, postId)` delegates to `bookmarkRepository.save(userId, postId)`; constructor injection wires `BookmarkRepository` and `DynamoDbClient` correctly, matching the `s3Client` pattern.
- [x] Verified by inspection: `app.bookmark.dynamodb-table` is configured in `application.yml` alongside `app.avatar.s3-bucket`, with an env var and a `Bookmarks` default.
- [x] Verified by inspection: `BookmarkRepository.save` builds an `updateItem` request — `.key(...)` sends `userId` as a String matching the table's partition key, `.updateExpression("ADD postIds :postId")` with `.expressionAttributeValues` sending `:postId` as a singleton Number Set (`.ns(...)`). This matches the one-item-per-reader design and should compile and run correctly; not yet exercised against the live table.
- [ ] **Next: expose `bookmarkPost` through a controller endpoint** (no "bookmark" route exists yet in `UserController`/`AuthController`). Decide the route shape (e.g. `POST /api/users/{userId}/bookmarks/{postId}`), add the mapping, and call `userService.bookmarkPost(...)`. Then try it against the live `Bookmarks` table to confirm the `ADD` actually lands.

**How to resume:** ask “Continue my AWS lab.” Inspect the current artifact first. Give one useful AWS outcome per lesson rather than pausing for each line, and update this checkpoint after review.

**Full track:** sandbox & billing → S3 avatars and IAM → **DynamoDB bookmarks (current)** → VPC networking → ECS/RDS → HTTPS deployment → reliable events and caching → releases and observability → recovery and cost control. Use the console for infrastructure labs; the CDK sections below are optional reference. Complete Phase 0 before creating sandbox resources.

**Read this before building.** Use the phase headings as milestones and numbered items as lessons. A lesson describes a deliverable, not the amount of code to write in one sitting. Split it into smaller edits as needed. Only checked items under **Resume here** are verified learner progress. File names for future stacks and scripts are proposed locations, not files you should already have.

**Tools and environments:** Java 17 and Maven for service code; Docker Compose for local PostgreSQL, Kafka and Redis; Node/npm for React and CDK; AWS CLI v2 for sandbox access. Start in the existing repo. Keep sandbox data, credentials and stacks separate from any existing deployment. You do not need a running AWS cluster for the Java lessons. Before provisioning paid resources, choose a region, lab budget and teardown time in Phase 0.

### 0 · Set up your own sandbox

1. Create a named CLI profile for a short-lived sandbox session. Run `aws sts get-caller-identity --profile <profile>`: the account and role are the identity that will make changes.
2. Choose one region and a spending threshold. Configure a budget alert and confirm its notification address. A budget alert is a notification, not a spending cap.
3. Write `scripts/aws-lab-check.sh` to require the intended profile and region. Compare the actual account with the expected sandbox account and exit on a mismatch. Call it before deploys.
4. Choose shared `Project` and `Environment` tags. Use those on every stack so the costs in Phase 8 correspond to this lab.
- **Try it:** run the script and see the account and region your next deployment will use.

### 1 · Ship better avatar replacement in Java

**Finish line:** a user can replace an avatar without changing its browser URL. Old avatars still load. A failed upload or database save doesn’t remove the working picture. Here is the whole Phase 1 sequence; teach one edit per sitting.

| Step | Small development edit | Why / hint |
|---|---|---|
| 1–2 · Verified | Centralize the existing key rule; upload before deleting alternate formats. | `7.png` is an S3 object **key**, not a browser URL. |
| 3 | Close the download stream in `UserController.getAvatar`. | Java closes a try-with-resources stream even if reading throws. |
| 4 | Set the content type on the S3 upload request in [`storeAvatar`](../user-service/src/main/java/com/blog/user/service/UserService.java). | The download already reads this metadata. A PNG should come back as `image/png`. |
| 5 | Define one Spring-managed `S3Client` bean. | Let Spring create and close the client; let the SDK find AWS credentials. |
| 6 | Receive that client in the `UserService` constructor instead of constructing it in the field. | Follow the existing `UserRepository` constructor pattern. |
| 7 | Move the bucket name into application configuration supplied by the environment. | Keep the same Java property name; don’t bake a personal bucket into a production default. |
| 8 | Add a nullable `avatar_object_key` column to the sandbox users table. | Nullable means existing profiles can keep working without a backfill. |
| 9 | Map that column on the [`User` entity](../user-service/src/main/java/com/blog/user/entity/User.java). | Keep `avatarUrl` for React; the new field is internal storage metadata. |
| 10 | In `getAvatarPath`, read the stored key directly when present. | When it’s absent, keep the existing extension lookup. Ship this reader before switching the writer. |
| 11 | Add a helper that generates a **new** key per upload, e.g. `avatars/7/<uuid>.png`. | Even two PNG uploads must have different keys. Keep `avatarKey` for legacy reads. |
| 12 | Switch the writer: upload under the new key, save it on the profile, and remove the pre-save deletion loop. | Keep `/api/users/7/avatar` unchanged. For this intermediate step it’s OK to retain the old object. |
| 13 | Retire the previous object only after the new profile reference commits. | Capture the old key before replacing it. For legacy profiles, clean up the old flat keys only after the switch. |
| 14 | Handle orphaned uploads and cleanup failures. | On confirmed rollback remove the new object. If commit status is uncertain, check the stored reference before deleting anything; log failed cleanup for retry. |

**Phase 1 complete when:** upload a JPEG in the sandbox, replace it with a PNG, then replace it with another PNG. Refresh the same profile URL. The latest image should load, the database should identify its exact S3 key, and a profile with only a legacy key should still display. Then continue to Phase 2 to create the private bucket and its IAM policy from code.

### 2 · Create private storage with AWS CDK

1. After Phase 0, initialize a TypeScript CDK app under `infra/aws/`. Pin dependencies. Synthesize an empty `StorageStack`; inspect the CloudFormation template before deploying anything.
2. In `infra/aws/lib/storage-stack.ts`, define a **new** private bucket with Block Public Access. Let the stack name it; do not adopt or replace your original avatar bucket.
3. Enable versioning and add a lifecycle rule for noncurrent versions. Choose a retention window long enough for your Phase 8 restore exercise. Decide explicitly whether destroying the stack retains the bucket.
4. Define a policy allowing `GetObject`, `PutObject`, and `DeleteObject` on `avatars/*` for this bucket. A bucket ARN and an object ARN refer to different things. Use a fresh lab profile with new-format avatars; legacy flat keys need separate permissions only if you migrate them.
5. Output the bucket name. Bootstrap the intended account/region, inspect `cdk diff`, deploy, and supply the output as the user service’s bucket setting. Keep credentials out of the repo.
- **Try it:** point your local app at the new bucket using your sandbox profile and upload through the UI. [CDK guide](https://docs.aws.amazon.com/cdk/v2/guide/home.html)

### 3 · Build the network your services need

1. In `infra/aws/lib/network-stack.ts`, allocate a VPC address range and subnets in two availability zones. Name the three uses: public load balancer, private apps, isolated database. A subnet is an address range; its routes determine where its packets can go.
2. Give public subnets a route to the internet gateway. Leave the database subnets without an internet route.
3. Define separate security groups for the load balancer, gateway, domain services and database. Grant each hop from its caller’s group on the receiving port. Include Feign calls; the gateway is not their caller.
4. Associate an S3 gateway endpoint with the app route tables. Add a private-task egress plan: NAT, or ECR API/registry, S3, Secrets Manager and CloudWatch Logs endpoints as required. An S3 endpoint alone cannot start the container.
5. Export subnet and security-group references to later stacks. Inspect the proposed NAT/endpoint counts in `cdk diff` and price them before deployment; they may bill while idle.
- **Try it:** inspect the deployed route tables. Find the S3 path from an app subnet and the distinct path used for container startup. Price NAT and interface endpoints before leaving them running.

### 4 · Deploy one working service with ECR, ECS, and RDS

1. Create an ECR repository for `tag-service`: its create/read flow needs PostgreSQL but not Kafka or Redis. Build its Dockerfile using the repo root as build context. Push a commit-tagged image and record its digest.
2. In `infra/aws/lib/data-stack.ts`, define private RDS PostgreSQL, a database subnet group, and a generated secret. Give tag-service its own DB login and a connection path from its security group.
3. In `compute-stack.ts`, define the ECS cluster and one Fargate task. Match the image CPU architecture, set memory/CPU, use the image digest, and disable Eureka for this slice.
4. Define an **execution role** for ECS to pull images, inject secrets and deliver container logs. Define a separate **task role** for AWS API calls from Java. Tag-service needs no avatar permissions; attach the Phase 2 policy only to the user-service task role when that service is added.
5. Run one private service task with a short-retention log group. If it stops, read its ECS stopped reason first; if it runs but cannot reach Postgres, check its logs, DB host and security groups.
- **Try it:** create a tag from an in-VPC client, replace the ECS task, and fetch that same tag. The container changed; its data stayed.

### 5 · Put the blog on HTTPS

1. Start with gateway → tag-service. Choose ECS Service Connect for private names; disable Eureka on this deployment. Configure the gateway route to use tag-service’s private name. Keep domain services off the public load balancer.
2. Introduce versioned SQL migrations, including Phase 1’s avatar column. Apply them to sandbox data before switching Hibernate from automatic updates to schema validation.
3. Define `edge-stack.ts`: an ALB targeting healthy gateway tasks, a DNS name you control and an ACM certificate in the ALB’s region. Without a domain, complete internal routing first and leave custom HTTPS pending.
4. Build React and publish `dist/` to a **separate** private site bucket. Use CloudFront Origin Access Control for that origin. Configure `/api/*` to use the ALB over HTTPS, forward authorization, query strings and required methods, and disable API response caching. Use a certificate in `us-east-1` if adding a custom CloudFront hostname.
5. **Dependency handoff:** the gateway/tag slice can run now. Before adding post, user, comment and reaction services, complete Phase 6’s sandbox dependency wiring or use an explicitly supported lab profile. If the budget permits only local dependencies, demonstrate the full journey locally and label the AWS deployment as a partial slice.
6. Add each supported service separately: task, DB credentials, private name, and its Feign/dependency URLs. Configure the user task’s S3 region/bucket/role and inject the JWT secret at the required services. Review a single request in the logs before adding the next service.
7. Bind mutations to a verified caller at the service boundary. Use a public author DTO without email. Confirm from the UI that another account cannot edit the first user’s post before inviting readers.
- **Try it:** from one HTTPS URL, log in, upload an avatar, publish a post, and open it as a reader.

### 6 · Make a comment survive a Kafka outage

1. Start in Compose. Follow `comment-created` from [`CommentService`](../comment-service/src/main/java/com/blog/comment/service/CommentService.java) to the post service’s listener. Identify the comment row (source of truth) and the displayed count (derived data).
2. Add an outbox table containing an event ID, topic, payload and delivery state. Save the comment and its pending event in the **same SQL transaction**.
3. Write a publisher that retries pending records and marks a row sent only after broker acknowledgement. A crash before marking the row can cause redelivery; use the same event ID on retry.
4. In post-service, record processed event IDs with a unique constraint. Save the ID and increment the counter in one transaction so a repeated event does not change the count twice.
5. Make the Kafka bootstrap setting consistent across producers, consumers and deployment config. For the costed AWS lab, configure Amazon MSK endpoints, private network access, TLS and the client permissions/authentication mode your cluster uses.
6. Connect the post cache to ElastiCache with the appropriate TLS and credentials. Read a post cold, then warm; change it and observe when the cached value is evicted. Pass the broker and cache settings back to Phase 5. If using Compose only, keep these AWS deployment tasks pending.
- **Try it:** pause the publisher, add a comment, then resume it. Watch the pending outbox row clear and the displayed comment count catch up.

### 7 · Deploy from a commit and see what happened

1. Configure a narrowly scoped deploy role using [GitHub OIDC on AWS](https://docs.github.com/en/actions/how-tos/secure-your-work/security-harden-deployments/oidc-in-aws). Restrict trust to this repo and the staging environment. The workflow needs no permanent AWS keys.
2. In `.github/workflows/deploy-staging.yml`, compile, build once, push to ECR and capture the digest. Keep existing project checks. Use the digest rather than a mutable `latest` tag.
3. Register a new task revision, update ECS and wait for service stability. Enable deployment failure detection and rollback. Record the last working digest; image rollback does not undo an incompatible schema migration.
4. Add a request identifier to structured logs and propagate trace context through Feign. Follow one request across two services without logging tokens or private request bodies.
5. Build a CloudWatch dashboard for target health, request errors and latency. Add an alarm with a confirmed subscriber. Exercise a bad **sandbox** revision and find the deployment event and logs that explain its rollback.
- **Try it:** deploy a visible change to staging and follow one browser request from the gateway to its service logs.

### 8 · Recover the app and bring the bill down

1. Choose how long recovery may take and how much recent data may be lost. Seed a timestamped post and avatar; record the referenced object key and available S3 version alongside the RDS recovery point.
2. Write a sandbox restore script that creates a **new** DB instance from backup. Repoint a disposable staging task, not the original service. Recover the referenced S3 object version if necessary; a DB backup does not restore an S3 bucket.
3. Open the restored post and avatar together. Compare the recovered timestamp with the recovery point, and elapsed restore time with the target.
4. Use a trace to find repeated author/tag calls in the feed. Add pagination or a batch lookup. Compare request count and latency on the same seeded data before considering more ECS tasks.
5. Write teardown commands in dependency order: edge/compute first, then data, storage and network. Check retained snapshots, bucket versions, registry images, logs, NAT and endpoints. Compare tagged spend with the estimate after billing data arrives.
- **Try it:** open a restored post and its avatar, then remove the recovery environment. You now have a feature you built, infrastructure you can recreate, and a deployment you know how to operate.

**Track complete when:** using the repo and your runbook, a teammate can deploy the supported sandbox slice; you can trace a user request, recover its data into a fresh environment, roll back a bad app revision, and explain what still costs money after teardown. Keep local-only and actually deployed milestones distinct in the checkpoint.
