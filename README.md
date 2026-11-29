# Job Scheduler

A full-stack job scheduling application built with **Java, Spring Boot, React, and TypeScript**. Create and monitor background jobs through a web dashboard, with support for asynchronous execution, automatic retries, execution timeouts, and job status tracking.

## Tech Stack

**Backend**
- Java 21
- Spring Boot 3.5.14
- Spring Data JPA
- H2 Database
- Maven
- REST API

**Frontend**
- React 19
- TypeScript
- Vite

## Features

- Create and execute PRINT and HTTP_CALL jobs.
- Execute jobs asynchronously using Java's ExecutorService.
- Automatically retry failed jobs, with a configurable maximum number of attempts.
- Handle execution timeouts and failures.
- Track job statuses: PENDING, RUNNING, RETRYING, COMPLETED, FAILED, and CANCELLED.
- Monitor job activity through a React dashboard.

## Prerequisites

Install the following before running the application:

- [Java 21](https://www.oracle.com/java/technologies/downloads/)
- [Node.js and npm](https://nodejs.org/)
- [Maven](https://maven.apache.org/download.cgi) (unless using the Maven Wrapper included in the repository)

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/ArmaanS1352/scheduler.git
cd scheduler
```

### 2. Start the backend

Open a terminal in the `backend` directory:

```bash
cd backend
mvn spring-boot:run
```

Alternatively, if the Maven Wrapper is included:

**Windows**
```bash
.\mvnw.cmd spring-boot:run
```

**macOS / Linux**
```bash
./mvnw spring-boot:run
```

The Spring Boot application will start at:

`http://localhost:8080`

The application uses an embedded H2 database, so no separate database installation or configuration is required.

### 3. Start the frontend

Open a second terminal in the `frontend` directory:

```bash
cd frontend
npm install
npm run dev
```

Vite will provide a local development URL, typically:

`http://localhost:5173`

Open that URL in your browser to access the dashboard.

## Testing

Once both the backend and frontend are running, you can create jobs through the dashboard.

### PRINT Job

1. Select `PRINT` as the job type.
2. Enter a message.
3. Click **Create Job**.
4. Check the backend console for the printed message and the dashboard for the job's status.

### HTTP_CALL Job

1. Select `HTTP_CALL` as the job type.
2. Enter a complete URL, including the protocol.
3. Click **Create Job**.

For example:

```text
https://httpbin.org/get
```

The application will send an HTTP GET request to the specified URL.

### Testing Failure and Retries

To test failure handling, submit an HTTP_CALL job with an invalid URL, such as:

```text
not-a-valid-url
```

The job should fail and enter the retry process until it reaches its maximum number of attempts.

## API Endpoints

The backend exposes the following REST endpoints:

| Method | Endpoint | Description |
|---|---|---|
| POST | `/jobs` | Create a job |
| GET | `/jobs` | Retrieve all jobs |
| GET | `/jobs/{id}` | Retrieve a job by ID |
| PATCH | `/jobs/{id}/cancel` | Cancel a job |
| GET | `/jobs/status/{status}` | Retrieve jobs by status |

## Building the Frontend

To create a production build:

```bash
cd frontend
npm run build
```

The generated files will be placed in the `frontend/dist` directory.
