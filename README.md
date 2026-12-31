# Job Scheduler

A full-stack job scheduling and website monitoring application with asynchronous execution, automatic retries, and locally powered AI. Includes a custom vector search and RAG pipeline for retrieving and investigating historical website content.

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

- Create and execute background jobs with asynchronous processing, automatic retries, execution timeouts, and status tracking.
- Schedule website monitors that track availability, response times, and content changes while storing historical snapshots.
- Generate AI-powered analyses of individual website changes and historical website content using locally hosted Ollama models.
- Automatically index website snapshots into a custom in-memory vector store using text chunking and Ollama embeddings.
- Perform metadata-filtered cosine similarity search and use retrieved website content in a RAG pipeline to generate context-grounded answers.



## Prerequisites

Install the following before running the application:

- [Java 21](https://www.oracle.com/java/technologies/downloads/)
- [Node.js and npm](https://nodejs.org/)

Maven does not need to be installed separately because the repository includes the Maven Wrapper.

**Required for AI features:**

- [Ollama](https://ollama.com/)

The scheduling and basic website monitoring features can run independently of Ollama. AI analysis, embedding generation, indexing, and investigation require Ollama to be running.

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

The backend API runs at:

`http://localhost:8080`

### 3. Start the frontend

Open a second terminal in the repository root and navigate to the frontend:

```bash
cd scheduler-ui
npm install
npm run dev
```

Open the Vite-provided local development URL, typically:

`http://localhost:5173`

## Setting Up Ollama

The application uses Ollama for both language model inference and embedding generation.

### 1. Install Ollama

Download and install Ollama:

https://ollama.com/download

Make sure Ollama is running before using the AI features.

### 2. Download the required models

Download a language model for AI analysis:

```bash
ollama pull qwen2.5:14b
```

Download the embedding model:

```bash
ollama pull nomic-embed-text
```

The language model generates responses, while the embedding model converts website text and user questions into vectors for semantic search.

You can use another compatible language model depending on your available hardware.

Check installed models with:

```bash
ollama list
```

### 3. Configure the backend

Configure the Ollama connection in the backend's `application.properties` file:

```properties
ollama.base-url=http://localhost:11434
ollama.model=qwen2.5:14b
```

Make sure the configured language model matches an installed Ollama model.

The embedding service must also be configured to use:

```text
nomic-embed-text
```

If you change either model, make sure the corresponding model is installed locally.

The default Ollama address is `http://localhost:11434`.

Restart the Spring Boot backend after changing the configuration.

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

1. Create a website monitor.
2. Enter the URL of the website you want to monitor.
3. Enter a check interval in minutes.
4. Click **Create Monitor**.

Example:

```text
URL: https://google.com
Interval: 5
```

The monitor will be created and enabled by default.

The background scheduler periodically checks for monitors that are due for execution and creates a WEBSITE_MONITOR job for each check.

Monitoring results are stored as individual MonitorCheck records. These include availability, HTTP status code, response time, and whether the website's content has changed since the previous successful check.

Each monitoring execution also appears in the All Jobs section of the dashboard.

### Testing Change Analysis

1. Create a website monitor.
2. Allow it to capture an initial snapshot.
3. Wait for the website's content to change and for another snapshot to be captured.
4. Open the corresponding snapshot's Change Analysis option in the dashboard.

The backend extracts readable text from both snapshots and submits them to Ollama for comparison.

The generated analysis identifies meaningful differences rather than simply reporting raw HTML changes.

If the extracted content is unchanged, the application avoids unnecessary AI analysis.

### Testing History Analysis

1. Create a website monitor and allow it to accumulate multiple snapshots.
2. Select the History Analysis option for that monitor.
3. The backend retrieves its historical snapshots and submits their content to Ollama.
4. The generated analysis summarizes notable changes across the monitoring history.

The analysis is saved to the monitor so it can be reopened without generating another AI request. Users can also request a refreshed analysis.

### Testing Vector Indexing and Investigation

The application automatically indexes website snapshots when they are captured for the first time or when a content hash change results in a new snapshot.

The indexing process:

1. Retrieves the newly captured website snapshot.
2. Extracts readable text from its HTML.
3. Splits the text into overlapping chunks.
4. Generates an embedding for each chunk using `nomic-embed-text`.
5. Stores each chunk's embedding, original text, and metadata in the in-memory vector store.

Each vector record includes metadata identifying its monitor, snapshot, URL, capture timestamp, content hash, and chunk index.

After indexing completes, the application automatically performs a test investigation.

Currently, the investigation question is hardcoded as:

```text
What's the humidity?
```

The investigation process:

1. Converts the question into an embedding.
2. Searches the vector store for the most similar chunks.
3. Filters results to the relevant website monitor.
4. Retrieves the top matching chunks.
5. Combines the retrieved text into a context string.
6. Sends the question and context to Ollama.
7. Prints the generated answer in the backend console.

This provides an initial demonstration of retrieval-augmented generation: the model receives relevant information retrieved from previously captured website content rather than being asked to answer using its existing knowledge alone.

**Important:** Investigation currently runs automatically after every INDEX job and is not yet exposed as an independent frontend operation. The vector store is also in-memory, so restarting the backend clears its indexed records. Newly captured snapshots will be indexed again as monitoring continues.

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
