export interface Job {
    uuid: string
    name: string

    payload: string
    errorMessage: string | null

    jobType: "PRINT" | "HTTP_CALL" | "WEBSITE_MONITOR" | "AI"

    jobStatus:
          "PENDING"
        | "RUNNING"
        | "COMPLETED"
        | "FAILED" 
        | "RETRYING"
        | "CANCELLED"
        | "CHANGED"
        | "UNCHANGED"
        | "WAITING"
        | "UNAVAILABLE"
        | "AVAILABLE"
    
    attempts: number
    maxAttempts: number
    
    scheduledTime: string
    startedAt: string | null
    completedAt: string | null
    createdAt: string 
    result: string | null
}