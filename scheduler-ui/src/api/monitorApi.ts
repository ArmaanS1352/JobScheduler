import type { WebsiteMonitor } from "../types/WebsiteMonitor";
import type { MonitorCheck } from "../types/MonitorCheck";
import type { WebsiteSnapshot } from "../types/WebsiteSnapshot";

const API_URL = "http://localhost:8080/website_monitors"

export async function getAllMonitors(): Promise<WebsiteMonitor[]> {
    const response = await fetch(API_URL)
    if (!response.ok)
        throw new Error("Failed to fetch monitors")

    return response.json()
}

export async function getMonitor (id: string): Promise<WebsiteMonitor> {
    const response = await fetch(API_URL + "/" + id)
    if (!response.ok)
        throw new Error("Failed to fetch monitor by id")

    return response.json()
}

export async function createMonitor (url: string, interval: number) {
    const params = new URLSearchParams({url, interval: interval.toString()})
    const response = await fetch(API_URL + "?" + params.toString(), {
            method: "POST"
        })

    if (!response.ok)
        throw new Error("Failed to create monitor")
}

export async function toggleMonitor (id: string): Promise<WebsiteMonitor> {
    const response = await fetch(API_URL + "/" + id + "/toggle", {method: "PATCH"})
    if (!response.ok)
        throw new Error("Failed to toggle monitor")

     return response.json()
}

export async function getMonitorChecks(id: string): Promise<MonitorCheck[]> {
    const response = await fetch(API_URL + "/" + id + "/checks")
    if (!response.ok)
        throw new Error("Failed to fetch monitor checks")

    return response.json()
}

export async function getSnapshots (id: string): Promise<WebsiteSnapshot[]> {
    const response = await fetch(API_URL + "/" + id + "/snapshots")
    if (!response.ok)
        throw new Error("Failed to fetch snapshots!")

    return response.json()
}

export async function getSnapshot (id: string): Promise<WebsiteSnapshot> {
    const response = await fetch(API_URL + "/" + id + "/snapshot")
    if (!response.ok)
        throw new Error("Failed to fetch snapshot!")

    return response.json()
}

export async function analyzeMonitorHistory (id: string) {
    const response = await fetch(API_URL + "/" + id + "/analyze-history", {method: "POST"})
    if (!response.ok)
        throw new Error("Failed to request history analysis!")

    return response.json()
}