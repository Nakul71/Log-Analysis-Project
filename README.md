# ☁️ Cloud-Based Log Monitoring & Analysis System

A production-grade **Spring Boot** application that automates cloud infrastructure log collection, analysis, and alerting using **AWS services** — built for real-time operational intelligence.

---

## 🏗️ Architecture Overview

```
┌──────────────┐     ┌───────────┐     ┌──────────────┐     ┌───────────┐
│   EC2 App    │────▶│  S3 Logs  │────▶│ Lambda Func  │────▶│    SNS    │
│ (Spring Boot)│     │  Bucket   │     │ (Analyzer)   │     │  (Alert)  │
└──────┬───────┘     └───────────┘     └──────────────┘     └─────┬─────┘
       │                                                         │
       │              ┌───────────┐                              │
       └─────────────▶│CloudWatch │                     📧 Email/SMS
                      │ Metrics   │                      Notification
                      └───────────┘
```

**Flow:**
1. Spring Boot app runs on **EC2**, generating application logs
2. Logs are automatically uploaded to **S3** every 5 minutes (scheduled task)
3. S3 event triggers **AWS Lambda** to analyze log files
4. Lambda counts `ERROR` entries and publishes alerts via **SNS**
5. **CloudWatch** provides metrics and monitoring

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| **Framework** | Spring Boot 3.4.4 |
| **Language** | Java 17 |
| **Cloud** | AWS (EC2, S3, Lambda, IAM, SNS, CloudWatch) |
| **AWS SDK** | AWS SDK for Java v2 (2.25.8) |
| **Logging** | Log4j2 + SLF4J |
| **Build** | Maven |
| **Serialization** | Jackson |

---

## 📁 Project Structure

```
src/main/java/com/example/ec2/
├── Ec2Application.java        # Main entry point with scheduling enabled
├── EC2Controller.java         # REST API endpoints for EC2 & log operations
├── EC2Service.java            # EC2 instance management + scheduled S3 uploads
├── MyS3Client.java            # S3 upload/download operations
├── IAMRoleManager.java        # IAM role & instance profile provisioning
└── LogReportGenerator.java    # AWS Lambda handler for log analysis + SNS alerting
```

---

## 🚀 Key Features

### 🖥️ EC2 Instance Management
- Launch new EC2 instances programmatically (t2.micro, ap-south-1)
- Start/stop instances via REST API

### 📤 Automated Log Upload to S3
- **Scheduled every 5 minutes** — logs are auto-uploaded to S3
- Organized folder structure: `logs/{clientId}/{date}/app_{time}.log`
- Client-partitioned storage for multi-tenant readiness

### 🔍 Serverless Log Analysis (Lambda)
- Triggered automatically on S3 `PutObject` events
- Parses log files and counts `ERROR` occurrences
- Publishes alert reports via **SNS** (email/SMS notifications)

### 🔐 IAM Role Provisioning
- Programmatic creation of IAM roles with trust policies
- Attaches **S3**, **CloudWatch**, and **EC2** full-access policies
- Creates and links instance profiles for EC2

---

## 📡 REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/aws/ec2/launch` | Launch a new EC2 instance |
| `GET` | `/aws/ec2/start?instanceId={id}` | Start an existing EC2 instance |
| `GET` | `/aws/ec2/upload-log?localFilePath={path}&s3KeyName={key}` | Manually upload a log file to S3 |

---

## ⚙️ Prerequisites

- **Java 17+**
- **Maven 3.9+**
- **AWS Account** with configured credentials (`~/.aws/credentials`)
- **AWS Resources:**
  - S3 bucket (`my-log-storage-bucket-project`)
  - SNS Topic (ARN configured as Lambda environment variable `SNS_TOPIC_ARN`)
  - EC2 Key Pair (`Ec2Key`)

---

## 🏃 Getting Started

### 1. Clone the Repository
```bash
git clone https://github.com/Nakul71/Log-Analysis-Project.git
cd Log-Analysis-Project
```

### 2. Configure AWS Credentials
```bash
aws configure
# Enter your AWS Access Key, Secret Key, and Region (ap-south-1)
```

### 3. Build the Project
```bash
./mvnw clean install
```

### 4. Run the Application
```bash
./mvnw spring-boot:run
```

The application starts on `http://localhost:8080`.

---

## 🔧 Configuration

| Property | File | Description |
|---|---|---|
| `spring.application.name` | `application.properties` | App name (`ec2`) |
| `logging.level.root` | `application.properties` | Root log level (`INFO`) |
| S3 Bucket Name | `MyS3Client.java` | Target S3 bucket |
| AWS Region | `EC2Service.java` / `MyS3Client.java` | `AP_SOUTH_1` |
| EC2 AMI ID | `EC2Service.java` | `ami-076c6dbba59aa92e6` |
| Upload Interval | `EC2Service.java` | `300000 ms` (5 min) |

---

## 📊 AWS Services Integration

```mermaid
graph LR
    A[Spring Boot App] -->|Upload Logs| B[Amazon S3]
    B -->|Event Trigger| C[AWS Lambda]
    C -->|Count Errors| C
    C -->|Publish Alert| D[Amazon SNS]
    D -->|Notify| E[Email / SMS]
    A -->|Manage| F[Amazon EC2]
    A -->|Metrics| G[CloudWatch]
    H[IAM Roles] -->|Permissions| A
```

---

## 👤 Author

**Nakul Yadav**

---

## 📄 License

This project is for educational and demonstration purposes.
