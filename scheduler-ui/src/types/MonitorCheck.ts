import type { Job } from "./Job"
import type { WebsiteMonitor } from "./WebsiteMonitor"

export interface MonitorCheck {
    id: string
    monitor: WebsiteMonitor
    job: Job
    checkedAt: string
    available: boolean
    httpStatusCode: number | null
    responseTimeMs: number 
    contentChanged: boolean
    errorMessage: string | null
    snapshotId: string | null
}