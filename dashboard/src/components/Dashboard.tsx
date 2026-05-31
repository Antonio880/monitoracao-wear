import { HeartRateChart } from './HeartRateChart'
import { SpO2Chart } from './SpO2Chart'
import { AccelerometerChart } from './AccelerometerChart'

export function Dashboard() {
  return (
    <div className="dashboard">
      <header className="dashboard-header">
        <h1>Health Monitor Dashboard</h1>
        <p>Monitorização em tempo real</p>
      </header>
      <div className="dashboard-grid">
        <HeartRateChart />
        <SpO2Chart />
        <AccelerometerChart />
      </div>
    </div>
  )
}
