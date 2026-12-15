# Enterprise Product Management API

## Project Overview

Enterprise Product Management API is a Java Spring Boot REST application designed to demonstrate enterprise-level AWS DevOps implementation.

The project will integrate Terraform, Jenkins, Docker, Amazon ECR, Amazon EKS, Argo CD, Amazon Managed Prometheus, Amazon Managed Grafana and Amazon CloudWatch.

## Technology Stack

- Java 21
- Spring Boot 4.2.0
- Maven
- Spring Data JPA
- PostgreSQL
- H2
- Spring Boot Actuator
- Micrometer Prometheus Registry
- Git and GitHub

## Application Features

- Create products
- Retrieve all products
- Retrieve product by ID
- Update products
- Delete products
- Application health monitoring
- Prometheus metrics

## REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | /api/products | Create product |
| GET | /api/products | Get all products |
| GET | /api/products/{id} | Get product |
| PUT | /api/products/{id} | Update product |
| DELETE | /api/products/{id} | Delete product |
| GET | /actuator/health | Health check |
| GET | /actuator/prometheus | Prometheus metrics |

## Local Execution

```bash
mvn clean verify
mvn spring-boot:run
```

Application URL:

http://localhost:8080

Health endpoint:

http://localhost:8080/actuator/health

Prometheus metrics:

http://localhost:8080/actuator/prometheus

## Future DevOps Integration

1. Terraform infrastructure provisioning on AWS.
2. Jenkins CI pipeline.
3. Docker image creation.
4. Amazon ECR image registry.
5. Amazon EKS deployment.
6. Argo CD GitOps.
7. Amazon Managed Prometheus.
8. Amazon Managed Grafana.
9. Amazon CloudWatch monitoring.

## Repository

Application source code and CI/CD configuration will be maintained in GitHub.