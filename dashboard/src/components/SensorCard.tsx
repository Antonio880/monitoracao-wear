import type { ReactNode } from 'react'

interface SensorCardProps {
  title: string
  value: string
  unit: string
  color: string
  isConnected: boolean
  children: ReactNode
}

export function SensorCard({ title, value, unit, color, isConnected, children }: SensorCardProps) {
  return (
    <div className="sensor-card">
      <div className="sensor-card-header">
        <h2 style={{ color }}>{title}</h2>
        <span className={`status-dot ${isConnected ? 'connected' : 'disconnected'}`} />
      </div>
      <div className="sensor-card-value">
        <span className="value" style={{ color }}>{value}</span>
        <span className="unit">{unit}</span>
      </div>
      <div className="sensor-card-chart">
        {children}
      </div>
    </div>
  )
}
