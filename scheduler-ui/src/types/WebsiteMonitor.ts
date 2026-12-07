export interface WebsiteMonitor {
    uuid: string
    url: string
    intervalMinutes: number
    enabled: boolean
    lastContentHash: string | null
    lastCheckedAt: string | null
    nextCheckAt: string | null
}