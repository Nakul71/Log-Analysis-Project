package com.example.ec2;

import org.springframework.web.bind.annotation.*;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.ec2.Ec2Client;
import software.amazon.awssdk.services.ec2.model.*;

@RestController
@RequestMapping("/aws/ec2")
public class EC2Controller {

    private final EC2Service ec2Service;

    public EC2Controller(EC2Service ec2Service) {
        this.ec2Service = ec2Service;
    }

    @GetMapping("/launch")
    public String launchEC2Instance() {
        String instanceId = ec2Service.launchInstance();
        return "EC2 Instance Launched: " + instanceId;
    }

    @GetMapping("/start")
    public String startEC2(@RequestParam String instanceId) {
        return ec2Service.startEC2Instance(instanceId);
    }
    @GetMapping("/upload-log")
    public String uploadLog(@RequestParam String localFilePath, @RequestParam String s3KeyName) {
        return ec2Service.uploadLogToS3(localFilePath, s3KeyName);
    }

}

