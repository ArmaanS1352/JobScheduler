package com.armaan.scheduler.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.DefaultResponseErrorHandler;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import com.armaan.scheduler.Vector.IndexingService;
import com.armaan.scheduler.Vector.InvestigationService;
import com.armaan.scheduler.model.Job;
import com.armaan.scheduler.model.JobStatus;
import com.armaan.scheduler.model.JobType;
import com.armaan.scheduler.model.MonitorCheck;
import com.armaan.scheduler.model.WebsiteMonitor;
import com.armaan.scheduler.model.WebsiteSnapshot;
import com.armaan.scheduler.repository.JobRepository;
import com.armaan.scheduler.repository.MonitorCheckRepository;
import com.armaan.scheduler.repository.WebsiteMonitorRepository;
import com.armaan.scheduler.repository.WebsiteSnapshotRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;






@Service
public class JobService {
    private final JobRepository jobRepository;
    private final MonitorCheckRepository monitorCheckRepository;
    private final WebsiteMonitorRepository websiteMonitorRepository;
    private final WebsiteSnapshotRepository websiteSnapshotRepository;
    private final IndexingService indexingService;
    private final OllamaAiService aiService;
    private final InvestigationService investigationService;

    private final ObjectMapper objectMapper = new ObjectMapper(); 
    private final Map<JobType, ThrowingConsumer<Job>> registry = new EnumMap<>(JobType.class); 
    private final ExecutorService executor = Executors.newCachedThreadPool(); 
    private final ScheduledExecutorService timeoutExecutor = Executors.newScheduledThreadPool(1);
    private final Set<UUID> activeJobs = ConcurrentHashMap.newKeySet();

    private enum WorkerState {
        NOT_STARTED,
        RUNNING,
        FINISHED,
        CANCELLED_BEFORE_START
    }
    
    @Autowired
    public JobService (JobRepository jobRepository, MonitorCheckRepository monitorCheckRepository, WebsiteMonitorRepository websiteMonitorRepository,
                        WebsiteSnapshotRepository websiteSnapshotRepository, OllamaAiService aiService, IndexingService indexingService,
                        InvestigationService investigationService) 
    {
        this.jobRepository = jobRepository;
        this.monitorCheckRepository = monitorCheckRepository;
        this.websiteMonitorRepository = websiteMonitorRepository;
        this.websiteSnapshotRepository = websiteSnapshotRepository;
        this.indexingService = indexingService;
        this.aiService = aiService;
        this.investigationService = investigationService;
        registerDefaultHandlers();
    }


/*
-attempt to add job id to set, if it fails then the job's claimed by another thread, return
-init workerSubmitted as false because executor hasnt yet successfully taken the job even though its a valid pending task id
-if executor fails to receive the job, the inner try catch throws exception to the outer catch/finally which will release the job id
-if executor receives the job, the inner finally releases the id and the outer finally has no effect whether or not it runs
-point of the workerSubmitted var is in case 3 where job is submitted to executor but the job outlives the f.get timer so cancellation is
requested in the timeoutexception catch, but the request does not necessarily force immediate end of the job, but the code will immediately
move on to the finally block regardless and release the jobId while its still working if not for the check

-case 1: executor.submit throws before accepting the task, the outer finally releases the job id
-case 2: task submitted but timeout/interruption occurs before worker starts lambda execution, outer catch statements release job id
    -the catch/finally of a submitted task is in its function, if function exec never reached, finally not able to release the job id
-case 3: worker starts and completes or throws exception while running, workers finally releases job id
-case 4: worker starts but doesnt stop immediately after cancel request made, workers finally releases id whenever it finishes
    - atomicref workerstate maintains the jobs claimed status until the job is actually done, preventing it from being picked up again
*/
    public void execute(Job job) {
        ThrowingConsumer<Job> handler = registry.get(job.getJobType());
        
        if (handler == null) {
            markFailed(job, "No handler for job of type: " + job.getJobType());
            return;
        }
        if (!activeJobs.add(job.getUuid())) {
            return;
        }
        

        AtomicBoolean finished = new AtomicBoolean(false);
        AtomicReference<WorkerState> workerState = new AtomicReference<>(WorkerState.NOT_STARTED);
        AtomicReference<ScheduledFuture<?>> timeoutTaskRef = new AtomicReference<>();
        boolean workerSubmitted = false;

        try {
            markRunning(job);

            int timeLimit;
            switch (job.getJobType()) {
                case JobType.AI:
                    timeLimit = 60 * 5;
                    break;
                case JobType.INDEX:
                    timeLimit = 60 * 5;
                    break;
                default:
                    timeLimit = 10;
                    break;
            }
            

            Future<?> future;

            try {
                future = executor.submit(() -> {
                    if (!workerState.compareAndSet(WorkerState.NOT_STARTED, WorkerState.RUNNING))
                        return;

                    try {
                        handler.accept(job);
                        if (finished.compareAndSet(false, true))
                            markCompleted(job);
                    } catch (Exception e) {
                        if (finished.compareAndSet(false, true)) {
                            String error = e.getMessage() != null ? e.getMessage() : e.toString();
                            handleFailed(job, error);
                        }
                    } finally {
                        workerState.set(WorkerState.FINISHED);
                        activeJobs.remove(job.getUuid());
                        ScheduledFuture<?> timeoutTask = timeoutTaskRef.get();
                        if (timeoutTask != null)
                            timeoutTask.cancel(false);
                    }
                });

                workerSubmitted = true;
            } 
            catch (RuntimeException e) {
                if (finished.compareAndSet(false, true)) {
                    String error = e.getMessage() != null ? e.getMessage() : e.toString();
                    handleFailed(job, error);
                }
                return;
            }

            ScheduledFuture<?> timeoutTask = timeoutExecutor.schedule( () -> {
                if (!finished.compareAndSet(false, true))
                    return;

                future.cancel(true);
                if (workerState.compareAndSet(WorkerState.NOT_STARTED, WorkerState.CANCELLED_BEFORE_START))
                    activeJobs.remove(job.getUuid());

                handleFailed(job, "Execution timed out!");
            }, timeLimit, TimeUnit.SECONDS);

            timeoutTaskRef.set(timeoutTask);

            if (finished.get())
                timeoutTask.cancel(false);
        } 
        finally {
            if (!workerSubmitted) {
                activeJobs.remove(job.getUuid());
            }
        }
    }




    //called in constructor, builds the registry map
    //each handler is a method reference matching ThrowingConsumer<Job>
    public void registerDefaultHandlers() {
        registry.put(JobType.PRINT, this::handlePrint);
        registry.put(JobType.HTTP_CALL, this::handleHttpCall);
        registry.put(JobType.WEBSITE_MONITOR, this::handleWebsiteMonitor);
        registry.put(JobType.AI, this::handleAiAnalysis);
        registry.put(JobType.INDEX, this::handleIndexing);
    }


    private void handlePrint (Job job) {
        System.out.println("PRINT job payload: " + job.getPayload());
    }


    private void handleHttpCall (Job job) throws Exception {
        JsonNode node = objectMapper.readTree(job.getPayload());
        String url = node.get("url").asText();
        String method = node.path("method").asText();
        
        //simple client for http requests
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);
        RestTemplate rt = new RestTemplate(factory);

        if ("POST".equalsIgnoreCase(method)) {
            String body = node.path("body").asText();
            rt.postForEntity(url, body, String.class);
        } else {
            rt.getForEntity(url, String.class);
        }
    }


    private void handleAiAnalysis (Job job) throws Exception{
        Map<String, String> payload = objectMapper.readValue(job.getPayload(), new TypeReference<Map<String, String>>() {});
        String operation = payload.get("operation");
        switch (operation) {
            case "CHANGE": 
                handleChangeAnalysis(payload); break;
            case "HISTORY": 
                String result = handleHistoryAnalysis(payload); 
                job.setResult(result);
                WebsiteMonitor monitor = job.getMonitor();
                monitor.setHistoryAnalysis(result);
                websiteMonitorRepository.save(monitor);
                break;
            default:
                throw new IllegalArgumentException("Unknown AI operation: " + operation);
        }
    }

    private void handleChangeAnalysis (Map<String, String> payload) throws Exception {
        UUID old = UUID.fromString(payload.get("oldSnapshotId"));
        UUID newest = UUID.fromString(payload.get("newSnapshotId"));

        WebsiteSnapshot oldSnapshot = websiteSnapshotRepository.findById(old).orElseThrow(() -> new Exception("Snapshot not found."));
        WebsiteSnapshot newSnapshot = websiteSnapshotRepository.findById(newest).orElseThrow(() -> new Exception("Snapshot not found."));

        String oldParsed = aiService.extractText(oldSnapshot.getContent());
        String newParsed = aiService.extractText(newSnapshot.getContent());
        if (oldParsed.equals(newParsed)) {
            newSnapshot.setChangeAnalysis("No meaningful change.");
            websiteSnapshotRepository.save(newSnapshot);
            return; 
        }
        
        String input = """
            PREVIOUS SNAPSHOT:
            %s

            CURRENT SNAPSHOT:
            %s
            """.formatted(oldParsed, newParsed);

        String analysis = this.aiService.generateResponse(instructionsChange, input);
        newSnapshot.setChangeAnalysis(analysis);
        websiteSnapshotRepository.save(newSnapshot);
    }

    private String handleHistoryAnalysis (Map<String, String> payload) throws Exception {
        UUID id = UUID.fromString(payload.get("monitorId"));
        List<WebsiteSnapshot> allSnapshots = websiteSnapshotRepository.findByMonitor_IdOrderByCreatedAtAsc(id);

        String input = "";
        for (int i = 0; i < allSnapshots.size(); ++i) {
            String parsed = aiService.extractText(allSnapshots.get(i).getContent());
            input += "Snapshot number " + (i + 1) + ":\n" + parsed + "\n\n";
        }

        return aiService.generateResponse(instructionsHistory, input);
    }

    private void handleIndexing (Job job) {
        UUID snapshotId = UUID.fromString(job.getPayload());
        WebsiteSnapshot snapshot = websiteSnapshotRepository.findById(snapshotId).orElse(null);
        String parsed = aiService.extractText(snapshot.getContent());

        Map<String, Object> metadata = new HashMap<>();
        metadata.put("monitorId", snapshot.getMonitor().getUuid());
        metadata.put("snapshotId", snapshotId);
        metadata.put("url", snapshot.getMonitor().getURL());
        metadata.put("contentHash", snapshot.getContentHash());
        metadata.put("capturedAt", snapshot.getCreatedAt());

        indexingService.index(parsed, metadata);
        //indexingService.printAllRecords();
        try {
            String response = investigationService.investigate("Whats the humidity?", snapshot.getMonitor().getUuid(), 2);
            System.out.println(response);
        } catch (Exception e) {System.out.println("OllamaService errored generating this response. " + e.getMessage());}
    }
    

    private void handleWebsiteMonitor (Job job) throws Exception{
        WebsiteMonitor websiteMonitor = job.getMonitor();
        if (websiteMonitor == null)
            throw new Exception("no monitor");
        
        String url = websiteMonitor.getURL();

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);
        RestTemplate rt = new RestTemplate(factory);
        rt.setErrorHandler(new DefaultResponseErrorHandler() {
            @Override 
            protected boolean hasError (HttpStatusCode statusCode) {
                return false;
            }
        });

        long start = System.nanoTime(), elapsedMs = 0;
        ResponseEntity<String> response = null;
        String errorMessage = null;
        try {
            response = rt.getForEntity(url, String.class);
        } catch (ResourceAccessException e) { 
            errorMessage = e.getMessage(); 
        } finally {
            elapsedMs = (System.nanoTime() - start) / 1000000;
            websiteMonitor.setLastCheckedAt(Instant.now());
        }


        Integer status = null; boolean available = false; String body = null;
        if (response != null) {
            status = response.getStatusCode().value();
            available = (status / 100) == 2;
            body = response.getBody();
        }

        String hash = null;
        if (body != null && available) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(body.getBytes(StandardCharsets.UTF_8));
            hash = HexFormat.of().formatHex(hashBytes);
        }


        boolean contentChanged = false;
        String previousHash = null;
        WebsiteSnapshot oldSnapshot = websiteMonitor.getLatestSnapshot();
        WebsiteSnapshot savedSnapshot = null;

        if (hash != null) {
            previousHash = websiteMonitor.getLastContentHash();
            websiteMonitor.setLastContentHash(hash);

            if (previousHash == null || !previousHash.equals(hash)) {
                WebsiteSnapshot newSnapshot = new WebsiteSnapshot(body, hash, websiteMonitor);
                savedSnapshot = websiteSnapshotRepository.save(newSnapshot);
                websiteMonitor.setLatestSnapshot(savedSnapshot);

                Job indexJob = new Job();
                indexJob.setJobType(JobType.INDEX);
                indexJob.setPayload(savedSnapshot.getID().toString());
                indexJob.setMonitor(websiteMonitor);
                createJob(indexJob);

                if (oldSnapshot != null) {
                    String oldParsed = aiService.extractText(oldSnapshot.getContent());
                    String newParsed = aiService.extractText(body);
                    contentChanged = !oldParsed.equals(newParsed);

                    Map<String, String> payload = new HashMap<>();
                    payload.put("oldSnapshotId", oldSnapshot.getID().toString());
                    payload.put("newSnapshotId", savedSnapshot.getID().toString());
                    payload.put("operation", "CHANGE");
                    String jsonPayload = objectMapper.writeValueAsString(payload);

                    Job aiJob = new Job();
                    aiJob.setJobType(JobType.AI);
                    aiJob.setPayload(jsonPayload);
                    aiJob.setMonitor(websiteMonitor);
                    createJob(aiJob);
                }
            }
        }

        
        MonitorCheck check = new MonitorCheck(websiteMonitor, job);
        check.setAvailable(available);
        check.setContentChanged(contentChanged);
        check.setResponseTimeMs(elapsedMs);
        check.setHttpStatusCode(status);
        check.setErrorMessage(errorMessage);
        if (savedSnapshot != null)
            check.setSnapshot(savedSnapshot);
        MonitorCheck savedCheck = monitorCheckRepository.save(check);

        websiteMonitor.setLatestCheck(savedCheck);
        websiteMonitorRepository.save(websiteMonitor);
    }







    private interface ThrowingConsumer<T> {
        void accept(T t) throws Exception;
    }

    public Job createJob (Job job) {
        job.setJobStatus(JobStatus.PENDING);
        job.setAttempts(0);
        job.setMaxAttempts(3);

        if (job.getScheduledTime() == null) 
            job.setScheduledTime(Instant.now());

        return jobRepository.save(job);
    }

    public Job cancelJob (UUID id){
        Job job = getJob(id);

        if (job.getJobStatus() == JobStatus.RUNNING ||
            job.getJobStatus() == JobStatus.COMPLETED)
            throw new RuntimeException("Can't cancel running or completed job.");

        job.setJobStatus(JobStatus.CANCELLED);
        return jobRepository.save(job);
    }

    public Job getJob (UUID id) {
        return jobRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Job not found."));
    }

    public List<Job> getDueJobs() {
        return jobRepository.findByScheduledTimeBeforeAndStatusIn(
            Instant.now(), 
            List.of(JobStatus.PENDING, JobStatus.RETRYING)
        );
    }

    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    public List<Job> getJobsByStatus (JobStatus status) {
        return jobRepository.findByStatus(status);
    }

    public void markRunning (Job job) {
        job.setJobStatus(JobStatus.RUNNING);
        job.setStartedAt(Instant.now());
        job.setAttempts(job.getAttempts() + 1);
        jobRepository.save(job);
    }

    public void markCompleted (Job job) {
        job.setJobStatus(JobStatus.COMPLETED);
        job.setCompletedAt(Instant.now());
        job.setErrorMessage(null);
        jobRepository.save(job);
    }

    public void markFailed(Job job, String error) {
        job.setJobStatus(JobStatus.FAILED);
        job.setCompletedAt(Instant.now());
        job.setErrorMessage(error);
        jobRepository.save(job);
    }

    public void handleFailed (Job job, String error) {
        if (job.getAttempts() < job.getMaxAttempts())
            markRetrying(job, error);
        else
            markFailed(job, error);
    }

    public void markRetrying(Job job, String error) {
        long delaySeconds = 3;
        job.setScheduledTime(Instant.now().plusSeconds(delaySeconds));
        job.setJobStatus(JobStatus.RETRYING);
        job.setErrorMessage(error);
        jobRepository.save(job);
    }







    private static final String instructionsChange = """
    You are comparing two website snapshots.

    SNAPSHOT 1 is the older version.
    SNAPSHOT 2 is the newer version.

    Find what changed between them.

    Describe ONLY those changes. Do not summarize either
    snapshot or explain its subject matter.

    Output a maximum of 5 short bullet points.
    For each change, state what the old content said
    and what the new content says.

    Do not include anything that did not change.
    Do not use outside knowledge.

    If there are no meaningful changes, say:
    "No meaningful changes detected."

    Your entire response must consist of the change report.
    """;

    private static final String instructionsHistory = """
    You are analyzing the historical content of a website.

    You will receive a chronological sequence of website snapshots,
    ordered from oldest to newest.

    Analyze how the website's content has evolved over time.

    Identify the major changes, developments, and trends across
    the snapshots.

    Do not summarize each snapshot individually.
    Focus on the overall progression of the content.

    Do not use outside knowledge or make assumptions.

    Keep your response concise and organized using bullet points.

    Your entire response must consist of the historical analysis.
    """;
}
