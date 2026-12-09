import type { Job } from "../types/Job"

type JobStatusBadgeProps = {
    status: Job["jobStatus"]
}




function JobStatusBadge ( {status}: JobStatusBadgeProps) {
    const statusClasses = {
        PENDING: "status-pending",
        RUNNING: "status-running",
        RETRYING: "status-retrying",
        COMPLETED: "status-completed",
        FAILED: "status-failed",
        CANCELLED: "status-cancelled",
        CHANGED: "status-changed",
        UNCHANGED: "status-unchanged",
        WAITING: "status-waiting",
        UNAVAILABLE: "status-unavailable",
        AVAILABLE: "status-available"
    }


    return (
        <span className={`status-badge ${statusClasses[status]}`}>
            {status}
        </span>
    )
}

export default JobStatusBadge