import { useEffect, useState } from 'react'
import './App.css'
import type { Job } from './types/Job'
import { getJobs, createJob } from './api/jobApi'
import JobStatusBadge from './components/JobStatusBadge'

function App() {
	const [jobs, setJobs] = useState<Job[]>([])
	const [jobType, setJobType] = useState("PRINT")
	const [payload, setPayload] = useState("")
	const inputEmpty = payload.trim().length === 0
	const totalJobs = jobs.length
	const runningJobs = jobs.filter( job => job.jobStatus === "RUNNING" ).length
	const failedJobs = jobs.filter( job => job.jobStatus === "FAILED" ).length

	useEffect(() => {
		loadJobs()
		const interval = setInterval(loadJobs, 500)
		return () => clearInterval(interval)
	}, [])

	async function loadJobs() {
		try {
			const data = await getJobs()
			setJobs(data)
		} catch (error) {
			console.error(error)
		}
	}

	async function createJobHandler () {
		try {
			await createJob(jobType, payload)
			setPayload("")
			loadJobs()
		} catch (error) {
			console.error(error)
		}
	}


	










	return (
		<div className='dashboard'>
			<header className='dashboard-header'>
				<h1>Scheduler Dashboard</h1>
				<p>Monitor and manage your scheduled jobs.</p>
			</header>

			<section className='stats-grid'>
				<div className='stat-card'>
					<p>Total Jobs</p>
					<h2>{totalJobs}</h2>
				</div>

				<div className='stat-card'>
					<p>Running</p>
					<h2>{runningJobs}</h2>
				</div>

				<div className='stat-card'>
					<p>Failed</p>
					<h2>{failedJobs}</h2>
				</div>
			</section>
			
			<section className='create-job-card'>
				<div className='section-header'>
					<h2>Create a Job</h2>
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
						</select>
					</div>

					<div className='form-group'>
						<label htmlFor="payload">
							{jobType === "PRINT" ? "Message" : "URL"}
						</label>

						<input
							id='payload'
							value={payload}
							onChange={ (e) => setPayload(e.target.value) }
							placeholder={ jobType === "PRINT" ? "Enter a message to print" : "https://example.com"}
						/>
					</div>

					<button className='create-button' onClick={createJobHandler} disabled={inputEmpty}>
						Create Job
					</button>
				</div>
			</section>
			

			


			<table>
				<thead>
					<tr>
						<th>ID</th>
						<th>Type</th>
						<th>Status</th>
						<th>Attempts</th>
						<th>Scheduled Time</th>
					</tr>
				</thead>

				<tbody>
					{jobs.map((job) => (
						<tr key={job.uuid}>
							<td>{job.uuid.substring(0, 8)}</td>
							<td>{job.jobType}</td>
							<td>  <JobStatusBadge status={job.jobStatus}/>  </td>
							<td>{job.attempts} / {job.maxAttempts}</td>
							<td>{new Date(job.scheduledTime).toLocaleString()}</td>
						</tr>
					))}
				</tbody>
			</table>


		</div>
	)
}





export default App
