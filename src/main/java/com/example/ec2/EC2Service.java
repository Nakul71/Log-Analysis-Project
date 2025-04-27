package com.example.ec2;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.ec2.Ec2Client;
import software.amazon.awssdk.services.ec2.model.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class EC2Service {

    private final Ec2Client ec2Client;
    private final MyS3Client myS3Client;
    private final String localFilePath = "/home/ec2-user/app.log"; // your server log path

    // 👉 Hardcoded Client ID
    private final String clientId = "c12345";

    public EC2Service(MyS3Client myS3Client) {
        this.myS3Client = myS3Client;
        this.ec2Client = Ec2Client.builder().region(Region.AP_SOUTH_1).build(); // EC2 Client
    }

    public String launchInstance() {
        RunInstancesRequest runRequest = RunInstancesRequest.builder()
                .imageId("ami-076c6dbba59aa92e6")
                .instanceType(InstanceType.T2_MICRO)
                .maxCount(1)
                .minCount(1)
                .keyName("Ec2Key")
                .build();

        RunInstancesResponse response = ec2Client.runInstances(runRequest);
        return response.instances().get(0).instanceId();
    }

    public String startEC2Instance(String instanceId) {
        StartInstancesRequest request = StartInstancesRequest.builder()
                .instanceIds(instanceId)
                .build();

        StartInstancesResponse response = ec2Client.startInstances(request);
        return "EC2 Instance Started: " + response.startingInstances().get(0).instanceId();
    }

    @Scheduled(fixedRate = 300000) // Every 5 minutes (300,000 ms)
    public void uploadLogFileScheduled() {
        System.out.println("⏳ Scheduled task running: Uploading logs to S3...");

        String dynamicS3Key = generateDynamicS3Key();
        myS3Client.uploadFile(dynamicS3Key, localFilePath);

        System.out.println("Log file uploaded to S3 with key: " + dynamicS3Key);
    }

    public String uploadLogToS3(String localFilePath, String s3KeyName) {
        myS3Client.uploadFile(s3KeyName, localFilePath);
        return "Log uploaded to S3 as: " + s3KeyName;
    }

    private String generateDynamicS3Key() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HHmmss");

        String datePart = now.format(dateFormatter);
        String timePart = now.format(timeFormatter);

        // 👉 Folder structure with clientId
        return String.format("logs/%s/%s/app_%s.log", clientId, datePart, timePart);
    }
}