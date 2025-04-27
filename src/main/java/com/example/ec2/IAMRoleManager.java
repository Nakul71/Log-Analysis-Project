package com.example.ec2;

import software.amazon.awssdk.services.iam.IamClient;
import software.amazon.awssdk.services.iam.model.*;


import software.amazon.awssdk.services.iam.IamClient;
import software.amazon.awssdk.services.iam.model.*;
import software.amazon.awssdk.regions.Region;

public class IAMRoleManager {

    private static final String ROLE_NAME = "EC2LogRole";
    private static final String INSTANCE_PROFILE_NAME = "EC2LogProfile";

    public static void main(String[] args) {
        IamClient iamClient = IamClient.builder()
                .region(Region.AWS_GLOBAL)  // IAM is a global service
                .build();

        createIAMRole(iamClient);
        createInstanceProfile(iamClient);

        iamClient.close();
    }

    private static void createIAMRole(IamClient iamClient) {
        try {
            // Define Trust Policy for EC2 Role (Allows EC2 to assume this role)
            String trustPolicy = "{\n" +
                    "  \"Version\": \"2012-10-17\",\n" +
                    "  \"Statement\": [\n" +
                    "    {\n" +
                    "      \"Effect\": \"Allow\",\n" +
                    "      \"Principal\": { \"Service\": \"ec2.amazonaws.com\" },\n" +
                    "      \"Action\": \"sts:AssumeRole\"\n" +
                    "    }\n" +
                    "  ]\n" +
                    "}";

            // Create IAM Role
            CreateRoleRequest createRoleRequest = CreateRoleRequest.builder()
                    .roleName(ROLE_NAME)
                    .assumeRolePolicyDocument(trustPolicy)
                    .build();

            CreateRoleResponse createRoleResponse = iamClient.createRole(createRoleRequest);
            System.out.println("✅ IAM Role Created: " + createRoleResponse.role().arn());

            // Attach a Policy (Allow S3, CloudWatch, and EC2 Full Access)
            AttachRolePolicyRequest attachRolePolicyRequest = AttachRolePolicyRequest.builder()
                    .roleName(ROLE_NAME)
                    .policyArn("arn:aws:iam::aws:policy/AmazonS3FullAccess")  // S3 Full Access
                    .build();
            iamClient.attachRolePolicy(attachRolePolicyRequest);

            attachRolePolicyRequest = AttachRolePolicyRequest.builder()
                    .roleName(ROLE_NAME)
                    .policyArn("arn:aws:iam::aws:policy/CloudWatchFullAccess") // CloudWatch Full Access
                    .build();
            iamClient.attachRolePolicy(attachRolePolicyRequest);

            attachRolePolicyRequest = AttachRolePolicyRequest.builder()
                    .roleName(ROLE_NAME)
                    .policyArn("arn:aws:iam::aws:policy/AmazonEC2FullAccess") // EC2 Full Access
                    .build();
            iamClient.attachRolePolicy(attachRolePolicyRequest);

            System.out.println("✅ Policies Attached to Role: " + ROLE_NAME);

        } catch (IamException e) {
            System.err.println("❌ Error creating IAM Role: " + e.awsErrorDetails().errorMessage());
        }
    }

    private static void createInstanceProfile(IamClient iamClient) {
        try {
            // Create Instance Profile
            CreateInstanceProfileRequest instanceProfileRequest = CreateInstanceProfileRequest.builder()
                    .instanceProfileName(INSTANCE_PROFILE_NAME)
                    .build();

            iamClient.createInstanceProfile(instanceProfileRequest);
            System.out.println("✅ Instance Profile Created: " + INSTANCE_PROFILE_NAME);

            // Add Role to Instance Profile
            AddRoleToInstanceProfileRequest addRoleRequest = AddRoleToInstanceProfileRequest.builder()
                    .instanceProfileName(INSTANCE_PROFILE_NAME)
                    .roleName(ROLE_NAME)
                    .build();

            iamClient.addRoleToInstanceProfile(addRoleRequest);
            System.out.println("✅ Role added to Instance Profile");

        } catch (IamException e) {
            System.err.println("❌ Error creating Instance Profile: " + e.awsErrorDetails().errorMessage());
        }
    }
}
