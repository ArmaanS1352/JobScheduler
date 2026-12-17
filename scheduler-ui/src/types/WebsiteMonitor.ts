import type { MonitorCheck } from "./MonitorCheck"

export interface WebsiteMonitor {
    uuid: string
    url: string
    interval: number
    enabled: boolean
    lastContentHash: string | null
    lastCheckedAt: string | null
    nextCheckAt: string | null
    latestCheck: MonitorCheck | null
    createdAt: string 
    historyAnalysis: string | null
}