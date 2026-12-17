import { useEffect, useState } from 'react'
import './App.css'
import type { Job } from './types/Job'
import { getJobs, createJob } from './api/jobApi'
import JobStatusBadge from './components/JobStatusBadge'
import type { WebsiteMonitor } from './types/WebsiteMonitor'
import { analyzeMonitorHistory, createMonitor, getAllMonitors, getSnapshot, toggleMonitor } from './api/monitorApi'
import type { WebsiteSnapshot } from './types/WebsiteSnapshot'
import {RotateCw} from "lucide-react"

const jobConfig = {
		PRINT: {
			label: "Message",
			heading: "Enter a message to print...",
			placeholder: "Enter a message to print"
		},
		HTTP_CALL: {
			label: "URL",
			heading: "Enter a URL...",
			placeholder: "https://example.com"
		},
		WEBSITE_MONITOR: {
			label: "URL",
			heading: "Configure a website monitor",
			placeholder: "https://example.com"
		},
	}

function App() {
	const [jobs, setJobs] = useState<Job[]>([])
	const [jobType, setJobType] = useState("PRINT")
	const [payload, setPayload] = useState("")

	const [monitors, setMonitors] = useState<WebsiteMonitor[]>([])
	const [monitorInterval, setMonitorInterval] = useState("")
	const [activeChangeSnapshot, setActiveChangeSnapshot] = useState("")
	const [activeMonitorId, setActiveMonitorId] = useState("")

	const [analysisType, setAnalysisType] = useState<"CHANGE" | "HISTORY" | "REGENERATE" | null> (null)
	const [analysis, setAnalysis] = useState("")
	const [activeHistoryJob, setActiveHistoryJob] = useState("")
	const [snapshot, setSnapshot] = useState<WebsiteSnapshot | null>(null)

	const currConfig = jobConfig[jobType as keyof typeof jobConfig]
	const inputEmpty = payload.trim().length === 0 || (jobType === "WEBSITE_MONITOR" && monitorInterval.trim() === "")

	const totalJobs = jobs.length
	const runningJobs = jobs.filter( job => job.jobStatus === "RUNNING" ).length
	const failedJobs = jobs.filter( job => job.jobStatus === "FAILED" ).length

	useEffect(() => {
		loadJobs()
		loadMonitors()
		const interval = setInterval( () => {
			loadJobs()
			loadMonitors()
		}, 500)

		return () => clearInterval(interval)
	}, [])

	useEffect(() => {
		if (!activeHistoryJob) return

		const job = jobs.find(job => job.uuid === activeHistoryJob)
		if (!job) return

		if (job.jobStatus === "COMPLETED") {
			setAnalysis(job.result ?? "No analysis result was returned!")
			setActiveHistoryJob("")
		}
		else if (job.jobStatus === "FAILED") {
			setAnalysis(job.errorMessage ?? "History analysis failed!")
			setActiveHistoryJob("")
		}
	}, [jobs, activeHistoryJob])

	useEffect(() => {
		if (analysisType !== "CHANGE" || !activeChangeSnapshot) return

		async function pollSnapshot() {
			try {
				const data = await getSnapshot(activeChangeSnapshot)
				setSnapshot(data)

				if (data?.changeAnalysis) {
					setAnalysis(data.changeAnalysis)
					setActiveChangeSnapshot("")
				}
			} catch (error) {
				console.error(error)
			}
		}

		pollSnapshot()
		const interval = setInterval(pollSnapshot, 1000)
		return () => clearInterval(interval)
	}, [analysisType, activeChangeSnapshot])

	async function loadJobs() {
		try {
			const data = await getJobs()
			setJobs(data.sort((a, b) => 
				new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()))
		} catch (error) {
			console.error(error)
		}
	}
	
	async function loadMonitors() {
		try {
			const data = await getAllMonitors()
			setMonitors(data.sort((a, b) => 
				new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()))
		} catch(error) {
			console.error(error)
		}
	}

	async function createJobHandler () {
		try {
			if (jobType === "WEBSITE_MONITOR") {
				await createMonitor(payload, Number(monitorInterval))
				loadMonitors()
			}
			else {
				await createJob(jobType, payload)
				loadJobs()
			}
			setMonitorInterval("")
			setPayload("")
			
		} catch (error) {
			console.error(error)
		}
	}

	async function toggleMonitorHandler(id: string) {
		try {
			 const updated = await toggleMonitor(id)
			 setMonitors(monitors.map(monitor =>
				monitor.uuid === id ? updated : monitor
			 ))
		} catch (error) {
			console.error(error)
		}
	}

	async function analysisHandler(type: "CHANGE" | "HISTORY" | "REGENERATE", id: string) {
		setAnalysisType(type)
		setAnalysis("")
		setActiveHistoryJob("")
		setActiveChangeSnapshot("")

		try {

			if (type === "REGENERATE") {
				setActiveMonitorId(id)
				const job = await analyzeMonitorHistory(id)
				setActiveHistoryJob(job.uuid)
			}

			else if (type === "HISTORY") {
				setActiveMonitorId(id)
				const monitor = monitors.find(m => m.uuid === id)
				if (!monitor?.historyAnalysis) 
					analysisHandler("REGENERATE", id)
				else
					setAnalysis(monitor.historyAnalysis)
			}

			else if (type === "CHANGE"){
				setActiveChangeSnapshot(id)
			}

		} catch (error) {
			console.error(error)
			setAnalysis("Failed to request analysis!")
		}
	}



	

	return (
		<div className='dashboard'>
			<header className='dashboard-header'>
				<h1>Scheduler Dashboard</h1>
			</header>

			<section className='stats-grid'>
				<div className='stat-card'>
					<p>Total Jobs</p>
					<h2 className='stat-value total'>{totalJobs}</h2>
				</div>

				<div className='stat-card'>
					<p>Running</p>
					<h2 className='stat-value running'>{runningJobs}</h2>
				</div>

				<div className='stat-card'>
					<p>Failed</p>
					<h2 className='stat-value failed'>{failedJobs}</h2>
				</div>
			</section>
			
			<section className='create-job-card'>
				<div className='section-header'>
					<h2>{jobType === "WEBSITE_MONITOR" ? "Create a Website Monitor" : "Create a Job"}</h2>
					<p>Configure and submit a new scheduled task.</p>
				</div>

				<div className='job-form'>
					<div className='form-group'>
						<label htmlFor="jobType">Job Type</label>

						<select 
							id="jobType"
							value={jobType}
							onChange={ (e) => setJobType(e.target.value)}
						>
							<option value="PRINT">PRINT</option>
							<option value="HTTP_CALL">HTTP_CALL</option>
							<option value="WEBSITE_MONITOR">WEBSITE_MONITOR</option>
						</select>
					</div>

					<div className='form-group'>
						<label htmlFor="payload">
							{currConfig.label}
						</label>

						<h2 className='sub-label'>
							{currConfig.heading}
						</h2>

						<input
							id='payload'
							value={payload}
							onChange={ (e) => setPayload(e.target.value) }
							onKeyDown={(event) => {
                            	if (event.key === "Enter")
									createJobHandler()
							}}
							placeholder={currConfig.placeholder}
						/>

						{jobType === "WEBSITE_MONITOR" && (
							<input
								id='monitorInterval'
								//min='1'
								value={monitorInterval}
								onChange={ (e) => setMonitorInterval(e.target.value) }
								onKeyDown={(event) => {
                            	if (event.key === "Enter")
									1 + 1
								}}
								placeholder='Enter the interval in seconds you want the site polled'
							/>
						)}
					</div>

					<button className='create-button' onClick={createJobHandler} disabled={inputEmpty}>
						{jobType === "WEBSITE_MONITOR" ? "Create Monitor" : "Create Job"}
					</button>
				</div>
			</section>
			

			<section className='jobs-card'>

				<div className='section-header'>
					<h2>All Jobs</h2>
				</div>

				<div className='section-subheader'>
					<h3>Showing all jobs</h3>
					<h3>Refreshes automatically</h3>
				</div>

				<table className='jobs-table'>
					{/*<thead>
						<tr>
							<th>ID</th>
							<th>Type</th>
							<th>Status</th>
							<th>Attempts</th>
							<th>Scheduled Time</th>
						</tr>
					</thead>*/}

					<tbody>
						{jobs.map((job) => (
							<tr key={job.uuid}>
								<td>
									<div className='job-type'>{job.jobType}</div>
									<div className='job-id'>{job.uuid.substring(0, 8)}</div>
								</td>
								
								<td className='job-status-cell'>
									<JobStatusBadge status={job.jobStatus}/>
								</td>
							</tr>
						))}
					</tbody>
				</table>

			</section>


			<section className='monitors-card'>
				<div className='section-header'>
					<h2>Website Monitors</h2>
				</div>

				<div className='section-subheader'>
					<h3>Showing all monitors</h3>
					<h3>Refreshes automatically</h3>
				</div>

				<table className='monitors-table'>
					<tbody>
						{monitors.map( (monitor) => (
							<tr key={monitor.uuid}>

								<td>
									<div className='monitor-url'>
										{monitor.url.length > 70 ? monitor.url.substring(0, 71) + "....." : monitor.url}
									</div>
									<div className='monitor-interval'>Every {monitor.interval} seconds</div>
								</td>

								<td>
									{<JobStatusBadge status={
										!monitor.latestCheck 
											? "WAITING" 
											: monitor.latestCheck.available ? "AVAILABLE" : "UNAVAILABLE"}/>}
								</td>

								<td>
									{monitor.latestCheck ? monitor.latestCheck.responseTimeMs + "ms" : "-"}
								</td>

								<td>
									{monitor.lastCheckedAt ? new Date(monitor.lastCheckedAt).toLocaleString() : "Never checked"}
								</td>

								<td>
									{monitor.latestCheck?.contentChanged && monitor.latestCheck.snapshotId
										? (<button onClick={() => analysisHandler("CHANGE", monitor.latestCheck!.snapshotId!)}>
											<JobStatusBadge status='CHANGED'/>
										</button> )
										: (<JobStatusBadge status='UNCHANGED'/>)
									}					
								</td>

								<td className='enabled-button'>
									<button onClick={() => toggleMonitorHandler(monitor.uuid)}>
										{monitor.enabled ? "Disable" : "Enable"}
									</button>
								</td>

								<td className='enabled-button'>
									<button onClick={() => analysisHandler("HISTORY", monitor.uuid)}>
										History Analysis
									</button>
								</td>

							</tr>
						))}
					</tbody>
				</table>
			</section>


			{analysisType != null && (
				<div className='modal-overlay'>
					<div className='analysis-modal'>
						<div className='modal-header'>
							<h2>
								{analysisType == "CHANGE" ? "Change Analysis" : "History Analysis"}
							</h2>

							<button onClick={() => setAnalysisType(null)}>
								x
							</button>

							{analysisType !== "CHANGE" && (
								<button 
									onClick={() => analysisHandler("REGENERATE", activeMonitorId)}
									title='Regenerate history analysis'
									disabled={activeHistoryJob !== ""}
								>
									<RotateCw size={16}/>
								</button>
							)}
						</div>

						<div className='analysis-content'>
							{analysis || "Analysis will appear here..."}
						</div>
					</div>
				</div>
			)}
		</div>
	)
}





export default App
