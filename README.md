# Job Scheduler

A full-stack job scheduling application built with **Java, Spring Boot, React, and TypeScript**. Create, execute, and monitor background jobs through a web dashboard, with support for asynchronous execution, automatic retries, execution timeouts, job status tracking, automated website monitoring, and locally powered AI analysis.

## Tech Stack

**Backend**
- Java 21
- Spring Boot 3.5.14
- Spring Data JPA
- H2 Database
- Maven
- REST API
- Ollama (Local AI Integration)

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
- Compare extracted website content to identify meaningful changes.
- Generate AI-powered analysis of individual website changes.
- Generate AI-powered summaries of historical website changes.
- Run AI analysis locally through Ollama without requiring an external AI API.
- Monitor job activity and website monitors through a React dashboard.
- Automatically refresh dashboard data to display current jobs and monitors.

## Prerequisites

Install the following before running the application:

- [Java 21](https://www.oracle.com/java/technologies/downloads/)
- [Node.js and npm](https://nodejs.org/)

Maven does not need to be installed separately because the repository includes the Maven Wrapper.

**Optional: AI Features**

To use the AI-powered website analysis features, install [Ollama](https://ollama.com/).

Ollama allows the application to run language models locally. The scheduling and website monitoring features work independently of Ollama.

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

Open the Vite-provided local development URL, typically:

`http://localhost:5173`

## Using the AI Features (Ollama)

The application integrates with Ollama to provide locally powered AI analysis of monitored websites. These features allow users to investigate individual website changes and summarize changes across a monitor's history.

### 1. Install Ollama

Download and install Ollama from:

https://ollama.com/download

Ollama must be running locally before submitting AI analysis requests.

### 2. Download a language model

Open a terminal and download a model supported by Ollama:

```bash
ollama pull qwen2.5:14b
```

You can substitute another Ollama-compatible model depending on your available hardware and performance requirements.

To see your installed models:

```bash
ollama list
```

### 3. Configure the backend

Configure the Ollama connection in the backend's `application.properties` file:

```properties
ollama.base-url=http://localhost:11434
ollama.model=qwen2.5:14b
```

Make sure the configured model name matches a model installed in Ollama.

The default Ollama address is `http://localhost:11434`. If Ollama is running on a different machine or port, update the base URL accordingly.

Restart the Spring Boot backend after changing the configuration.

### 4. Use Change Analysis

1. Create a website monitor and allow it to collect at least two snapshots with different content.
2. When a meaningful content change is detected, locate the corresponding snapshot in the dashboard.
3. Open its Change Analysis option.
4. The backend submits the previous and current website content to Ollama for comparison.
5. The generated analysis is stored with the snapshot and displayed in the dashboard.

Change Analysis focuses on identifying and explaining meaningful differences between two versions of a website, rather than simply reporting raw HTML changes.

If the extracted website content is unchanged, the application avoids unnecessary AI analysis.

### 5. Use History Analysis

1. Create a website monitor and allow it to accumulate multiple snapshots.
2. Select the History Analysis option for that monitor.
3. The backend retrieves the monitor's historical snapshots and submits their content to Ollama.
4. The generated analysis summarizes notable changes across the website's monitoring history.
5. The analysis is saved to the monitor so it can be reopened without generating another AI request.

Users can also request a refreshed history analysis when they want to regenerate the summary using newer monitoring data.

### AI Execution

AI analysis is executed asynchronously through the application's job scheduling system.

AI jobs appear in the dashboard alongside other job types, allowing users to track their execution status and results.

Because language models run locally, performance depends on the selected model and available system resources. Larger models generally require more memory and processing power.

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
