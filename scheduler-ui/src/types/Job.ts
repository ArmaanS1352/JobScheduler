export interface Job {
    uuid: string
    name: string

    payload: string
    errorMessage: string | null

    jobType: "PRINT" | "HTTP_CALL"

    jobStatus:
          "PENDING"
        | "RUNNING"
        | "COMPLETED"
        | "FAILED" 
        | "RETRYING"
        | "CANCELLED"
    
    attempts: number
    maxAttempts: number
    
    scheduledTime: string
    startedAt: string | null
    completedAt: string | null
}