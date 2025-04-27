package com.example.ec2;

import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.nio.file.Paths;

@Component
public class MyS3Client {

    private final S3Client s3Client;
    private final String bucketName = "my-log-storage-bucket-project"; // 👉 Update this

    public MyS3Client() {
        this.s3Client = S3Client.builder()
                .region(Region.AP_SOUTH_1) // 👉 Update this if needed
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();
    }

    public void uploadFile(String keyName, String filePath) {
        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(keyName)
                    .build();

            s3Client.putObject(putObjectRequest, Paths.get(filePath));
            System.out.println("✅ File uploaded successfully to S3: " + keyName);
        } catch (S3Exception e) {
            System.err.println("❌ Error uploading file: " + e.awsErrorDetails().errorMessage());
        }
    }

    public void downloadFile(String keyName, String downloadPath) {
        try {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(keyName)
                    .build();

            s3Client.getObject(getObjectRequest, Paths.get(downloadPath));
            System.out.println("✅ File downloaded successfully from S3: " + keyName);
        } catch (S3Exception e) {
            System.err.println("❌ Error downloading file: " + e.awsErrorDetails().errorMessage());
        }
    }
}
