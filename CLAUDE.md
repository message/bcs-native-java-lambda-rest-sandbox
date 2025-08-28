# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Quarkus-based Java application designed to run as an AWS Lambda function with HTTP servlet support. It demonstrates how to create a native Java application optimized for serverless deployment.

**Technology Stack:**
- Quarkus 3.26.0 (Supersonic Subatomic Java Framework)
- Java 21
- AWS Lambda HTTP integration
- JAX-RS (REST endpoints)
- JUnit 5 for testing
- REST Assured for API testing
- Maven for build management

## Development Commands

### Running the Application
```bash
# Start in development mode with live coding
./mvnw quarkus:dev

# Access Dev UI at http://localhost:8080/q/dev/
```

### Building and Packaging
```bash
# Standard package (creates quarkus-run.jar in target/quarkus-app/)
./mvnw package

# Build uber-jar (single executable jar)
./mvnw package -Dquarkus.package.jar.type=uber-jar

# Run packaged application
java -jar target/quarkus-app/quarkus-run.jar
# OR for uber-jar:
java -jar target/*-runner.jar
```

### Native Compilation
```bash
# Build native executable (requires GraalVM)
./mvnw package -Dnative

# Build native executable in container
./mvnw package -Dnative -Dquarkus.native.container-build=true

# Run native executable
./target/bcs-native-java-lambda-servlet-sandbox-1.0.0-SNAPSHOT-runner
```

### Testing
```bash
# Run unit tests
./mvnw test

# Run integration tests
./mvnw integration-test

# Run all tests including native
./mvnw test -Pnative
```

## Architecture

**Package Structure:**
- `com.accolade` - Main package containing REST resources
- `HelloResource.java` - Simple REST endpoint demonstrating JAX-RS with AWS Lambda

**Key Resources:**
- `/hello` - Returns "Hello from AWS Lambda!"
- `/hello/{name}` - Returns personalized greeting

**Docker Support:**
Multiple Dockerfiles in `src/main/docker/`:
- `Dockerfile.jvm` - Standard JVM-based container
- `Dockerfile.native` - Native executable container
- `Dockerfile.native-micro` - Micro native container
- `Dockerfile.legacy-jar` - Legacy jar-based container

**AWS Lambda Integration:**
Uses `quarkus-amazon-lambda-http` extension to enable servlet applications to run in AWS Lambda environment.

**Configuration:**
- `application.properties` - Quarkus configuration (currently empty, using defaults)
- `pom.xml` - Maven configuration with Quarkus platform dependencies

## Testing Strategy

Tests use Quarkus Test framework with REST Assured for HTTP endpoint testing. The `@QuarkusTest` annotation enables full application context for integration testing.