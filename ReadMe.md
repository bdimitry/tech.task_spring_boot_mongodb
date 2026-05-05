# Spring Data Playground

Spring Boot playground for studying persistence patterns with MongoDB and PostgreSQL/Hibernate.

### Features

- Create / update / delete notes
- List notes with pagination (newest first) and optional tag filter
- Get note text via a dedicated endpoint
- Word statistics: unique words with counts, sorted by count (desc)

### Requirements

- Docker + Docker Compose (recommended)
  or
- Java 21 + Gradle

# Run with Docker Compose

Build and run:

```bash
docker compose up --build
```

### Stop

```bash
docker compose down
```

### Remove volumes (wipe MongoDB data)

```bash
docker compose down -v
```

# Run localy

### Start MongoDB

```bash
docker run --name notes-mongo -p 27017:27017 -d mongo:7
```

### Run the app

```bash
./gradlew bootRun
```

### Swager after bootrun

```bash
http://localhost:8080/swagger-ui/index.html#/
```

# Tests

```bash
./gradlew test
```
# GitHub

```bash
https://github.com/bdimitry/tech.task_spring_boot_mongodb
```
