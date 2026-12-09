import { useEffect, useState } from 'react'
import './App.css'
import type { Job } from './types/Job'
import { getJobs, createJob } from './api/jobApi'
import JobStatusBadge from './components/JobStatusBadge'
import type { WebsiteMonitor } from './types/WebsiteMonitor'
import { createMonitor, getAllMonitors, toggleMonitor } from './api/monitorApi'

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

	//createMonitor("https://www.worldometers.info/world-population/", 30)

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
							/*<tr key={job.uuid}>
								<td>{job.uuid.substring(0, 8)}</td>
								<td>{job.jobType}</td>
								<td>  <JobStatusBadge status={job.jobStatus}/>  </td>
								<td>{job.attempts} / {job.maxAttempts}</td>
								<td>{new Date(job.scheduledTime).toLocaleString()}</td>
							</tr>*/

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
									<div className='monitor-url'>{monitor.url}</div>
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
								{/*<td>
									{monitor.enabled ? "Enabled" : "Disabled"}
								</td>*/}
								<td>
									{monitor.lastCheckedAt ? new Date(monitor.lastCheckedAt).toLocaleString() : "Never checked"}
								</td>
								<td>
									{<JobStatusBadge status={monitor.latestCheck?.contentChanged ? "CHANGED" : "UNCHANGED" }/>}
								</td>
								<td className='enabled-button'>
									<button onClick={() => toggleMonitorHandler(monitor.uuid)}>
										{monitor.enabled ? "Disable" : "Enable"}
									</button>
								</td>
							</tr>
						))}
					</tbody>
				</table>
			</section>
		</div>
	)
}





export default App
