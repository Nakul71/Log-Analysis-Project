package com.example.ec2;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.S3Event;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

@Slf4j
public class LogReportGenerator implements RequestHandler<S3Event, String> {
    private final S3Client s3Client = S3Client.builder().build();
    private final SnsClient snsClient = SnsClient.builder().build();

    private final String snsTopicArn = System.getenv("SNS_TOPIC_ARN");  // Get SNS topic ARN from environment variables
    private final int ERROR_THRESHOLD = 5;  // Keeping threshold in case you want to use it later

    @Override
    public String handleRequest(S3Event event, Context context) {
        try {
            // Extract S3 bucket and object (file) key from the event
            String bucketName = event.getRecords().get(0).getS3().getBucket().getName();
            String objectKey = event.getRecords().get(0).getS3().getObject().getKey();

            // Log the event information
            log.error("Processing S3 object: " + bucketName + "/" + objectKey);

            // Fetch the file content from S3
            var response = s3Client.getObject(GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .build());

            // Read the content of the file into a string
            String fileContent = new BufferedReader(new InputStreamReader(response, StandardCharsets.UTF_8))
                    .lines().collect(Collectors.joining("\n"));

            // Count occurrences of "ERROR" in the log file
            long errorCount = fileContent.lines().filter(line -> line.contains("ERROR")).count();

            // Log the number of errors found
            log.error("Found " + errorCount + " ERROR logs.");

            // Always send the SNS alert
            String message = "🚨 ALERT: Found " + errorCount + " ERROR logs in file: " + objectKey;
            snsClient.publish(PublishRequest.builder()
                    .topicArn(snsTopicArn)
                    .subject("Log Error Alert 🚨")
                    .message(message)
                    .build());

            // Return success message
            return "Success";
        } catch (Exception e) {
            log.error("Exception: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
    public String helloWorld(){
        return "Hello World";
    }
}