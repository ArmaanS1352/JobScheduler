import type { Job } from "../types/Job";

const API_URL = "http://localhost:8080/jobs"

export async function getJobs(): Promise<Job[]> {
    const repsonse = await fetch(API_URL)

    if (!repsonse.ok)
        throw new Error("Failed to fetch jobs")

    return repsonse.json()
}

export async function createJob (jobType: string, payload: string) {
    switch (jobType) {
        case "HTTP_CALL":
            payload = JSON.stringify({url: payload, method: "GET"}); break;
    }

    const response = await fetch(API_URL, {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({jobType, payload})
    })

    if (!response.ok) {
        throw new Error ("Failed to create job!")
    }

    return response.json()
}

