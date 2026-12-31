import * as cdk from 'aws-cdk-lib/core';
import * as iam from 'aws-cdk-lib/aws-iam';
import * as s3 from 'aws-cdk-lib/aws-s3';
import { Construct } from 'constructs';

export class CdkStack extends cdk.Stack {
  constructor(scope: Construct, id: string, props?: cdk.StackProps) {
    super(scope, id, props);
    const bucket = new s3.Bucket(this, 'AvatarBucket', {
      blockPublicAccess: s3.BlockPublicAccess.BLOCK_ALL,
      removalPolicy: cdk.RemovalPolicy.RETAIN,
      versioned: true,
      lifecycleRules: [{
        id: 'ExpireOldAvatarVersions',
        prefix: 'avatars/',
        noncurrentVersionExpiration: cdk.Duration.days(30),
      }],
    });

    new iam.ManagedPolicy(this, 'AvatarObjectPolicy', {
      statements: [new iam.PolicyStatement({
        effect: iam.Effect.ALLOW,
        actions: ['s3:GetObject', 's3:PutObject', 's3:DeleteObject'],
        resources: [bucket.arnForObjects('avatars/*')],
      })],
    });

    new cdk.CfnOutput(this, 'AvatarBucketName', {
      description: 'Bucket name for AVATAR_S3_BUCKET',
      value: bucket.bucketName,
    });
  }
}
