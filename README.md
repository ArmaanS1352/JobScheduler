# Job Scheduler

A full-stack job scheduling application built with **Java, Spring Boot, React, and TypeScript**. Create, execute, and monitor background jobs through a web dashboard, with support for asynchronous execution, automatic retries, execution timeouts, job status tracking, and automated website monitoring.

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
- Automatically retry failed jobs, with a configurable maximum number of attempts.
- Track job statuses: PENDING, RUNNING, RETRYING, COMPLETED, FAILED, and CANCELLED.
- Schedule jobs for execution using a background scheduler.
- Create website monitors with configurable check intervals.
- Automatically execute periodic HTTP checks for enabled website monitors.
- Track website availability, HTTP status codes, and response times.
- Detect website content changes using SHA-256 content hashing.
- Monitor job activity and website monitors through a React dashboard.
- Automatically refresh dashboard data to display current jobs and monitors.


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

Open a terminal in the repository root and navigate to the backend then start the Spring App:

```bash
cd scheduler
```

**Windows:**
```powershell
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**
```bash
./mvnw spring-boot:run
```


### 3. Start the frontend

Open a second terminal in the repository root and navigate to the frontend:

```bash
cd scheduler-ui
npm install
npm run dev
```

Open the Vite provided a local development URL, typically:

`http://localhost:5173`


## Testing

Once both applications are running, you can create jobs and website monitors through the dashboard.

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

### WEBSITE_MONITOR

1. Select `WEBSITE_MONITOR` as the job type.
2. Enter the URL of the website you want to monitor.
3. Enter a check interval in minutes.
4. Click **Create Monitor**.

Example:

```text
URL: https://google.com
Interval: 5
```

The monitor will be created and enabled by default. The background scheduler periodically checks for monitors that are due for execution and creates a WEBSITE_MONITOR job for each check.

Monitoring results are stored as individual MonitorCheck records. These include availability, HTTP status code, response time, and whether the website's content has changed since the previous successful check.

Each monitoring execution also appears in the All Jobs section of the dashboard.

### Testing Failure Handling and Retries

To test job failure handling, submit an HTTP_CALL job with an invalid URL:

```text
not-a-valid-url
```

The job should fail and enter the retry process until it reaches its configured maximum number of attempts.

You can monitor its status transitions through the dashboard.

## API Endpoints

The backend exposes the following REST endpoints:

### Jobs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/jobs` | Create a job |
| GET | `/jobs` | Retrieve all jobs |
| GET | `/jobs/{id}` | Retrieve a job by ID |
| PATCH | `/jobs/{id}/cancel` | Cancel a job |
| GET | `/jobs/status/{status}` | Retrieve jobs by status |

### Website Monitors

| Method | Endpoint | Description |
|---|---|---|
| POST | `/website_monitors?url={url}&intervalMinutes={minutes}` | Create a website monitor |
| GET | `/website_monitors` | Retrieve all website monitors |
| GET | `/website_monitors/{id}` | Retrieve a monitor by ID |
| PATCH | `/website_monitors/{id}/toggle` | Enable or disable a monitor |
| GET | `/website_monitors/{id}/checks` | Retrieve a monitor's check history |

The backend API runs at `http://localhost:8080`.

## Building the Frontend

To create a production build:

```bash
cd scheduler-ui
npm run build
```

The generated production files will be placed in `scheduler-ui/dist/`.
