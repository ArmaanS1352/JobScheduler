# Job Scheduler

A full-stack job scheduling application built with **Java, Spring Boot, React, and TypeScript**. Create, execute, and monitor background jobs through a web dashboard, with support for asynchronous execution, automatic retries, execution timeouts, and job status tracking.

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
- Handle execution timeouts and execution failures.
- Track job statuses: PENDING, RUNNING, RETRYING, COMPLETED, FAILED, and CANCELLED.
- Monitor job activity through a React dashboard.
- View job details, execution attempts, scheduled times, and current statuses.

## Project Structure

```text
JobScheduler/
├── scheduler/                 # Spring Boot backend
│   ├── src/
│   ├── .mvn/
│   ├── pom.xml
│   └── mvnw
│
└── scheduler-ui/              # React frontend
    ├── src/
    ├── public/
    ├── package.json
    └── vite.config.ts
```

## Prerequisites

Install the following before running the application:

- [Java 21](https://www.oracle.com/java/technologies/downloads/)
- [Node.js and npm](https://nodejs.org/)

Maven does not need to be installed separately because the repository includes the Maven Wrapper.

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/ArmaanS1352/JobScheduler.git
cd JobScheduler
```

### 2. Start the backend

Open a terminal in the repository root and navigate to the backend:

```bash
cd scheduler
```

Start the Spring Boot application using the Maven Wrapper.

**Windows:**
```powershell
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**
```bash
./mvnw spring-boot:run
```

The backend will start at:

`http://localhost:8080`

The application uses an embedded H2 database, so no separate database installation or configuration is required.

### 3. Start the frontend

Open a second terminal in the repository root and navigate to the frontend:

```bash
cd scheduler-ui
npm install
npm run dev
```

Vite will provide a local development URL, typically:

`http://localhost:5173`

Open that URL in your browser to access the dashboard.

Both the backend and frontend must remain running while using the application.

## Testing

Once both applications are running, you can create jobs through the dashboard.

### PRINT Job

1. Select `PRINT` as the job type.
2. Enter a message.
3. Click **Create Job**.
4. Check the backend console for the printed message and the dashboard for the job's status.

### HTTP_CALL Job

1. Select `HTTP_CALL` as the job type.
2. Enter a complete URL, including the protocol.
3. Click **Create Job**.

Example:

```text
https://httpbin.org/get
```

The application will send an HTTP GET request to the specified URL.

### Testing Failure Handling and Retries

To test failure handling, submit an HTTP_CALL job with an invalid URL:

```text
not-a-valid-url
```

The job should fail and enter the retry process until it reaches its configured maximum number of attempts.

You can monitor its status transitions through the dashboard.

## API Endpoints

The backend exposes the following REST endpoints:

| Method | Endpoint | Description |
|---|---|---|
| POST | `/jobs` | Create a job |
| GET | `/jobs` | Retrieve all jobs |
| GET | `/jobs/{id}` | Retrieve a job by ID |
| PATCH | `/jobs/{id}/cancel` | Cancel a job |
| GET | `/jobs/status/{status}` | Retrieve jobs by status |

The backend API runs at `http://localhost:8080`.

## Building the Frontend

To create a production build:

```bash
cd scheduler-ui
npm run build
```

The generated production files will be placed in `scheduler-ui/dist/`.
