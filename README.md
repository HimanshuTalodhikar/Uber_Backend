# Uber Backend Microservices

This repository contains the backend microservices architecture for an Uber-like ride-hailing application.

## Microservices

- **ApiGateway**: Serves as the central entry point routing external requests to the respective internal microservices.
- **rider-service**: Manages rider data, handles ride requests, and user operations.
- **driver-service**: Manages driver profiles, real-time location tracking, and availability status.
- **matching-service**: The core engine responsible for matching ride requests from riders with the best available drivers.

## Technology Stack

- **Java & Spring Boot**: Core application framework.
- **Spring Cloud Platform**: Used for API Gateway and microservice infrastructure.
- **Apache Kafka**: Message broker enabling asynchronous, event-driven communication between services.
- **Redis**: In-memory data store used for fast caching (e.g., real-time driver locations).
- **MySQL**: Primary relational database for persistent storage of structured entities.

## Running Locally

A shell script is included to quickly spin up all the services:

```bash
# Make the script executable
chmod +x run-servers.sh

# Start the servers
./run-servers.sh
```

### Prerequisites

Please ensure the following infrastructure dependencies are running locally as configured in each microservice's `application.yaml`:

- **Java 17+**
- **Maven**
- **MySQL Server**
- **Apache Kafka (and Zookeeper/KRaft)**
- **Redis Server**
