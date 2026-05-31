import { LineChart, Line, XAxis, YAxis, CartesianGrid, ResponsiveContainer, Tooltip, Legend } from 'recharts'
import { format } from 'date-fns'
import { useSensorData } from '../hooks/useSensorData'
import { SensorCard } from './SensorCard'

export function AccelerometerChart() {
  const { readings, latest, isConnected } = useSensorData('accelerometer')

  const data = readings.map(r => ({
    time: format(new Date(r.recorded_at), 'HH:mm:ss'),
    x: r.accel_x != null ? parseFloat(r.accel_x.toFixed(2)) : null,
    y: r.accel_y != null ? parseFloat(r.accel_y.toFixed(2)) : null,
    z: r.accel_z != null ? parseFloat(r.accel_z.toFixed(2)) : null,
  }))

  const currentValue = latest
    ? `x:${latest.accel_x?.toFixed(1)} y:${latest.accel_y?.toFixed(1)} z:${latest.accel_z?.toFixed(1)}`
    : '--'

  return (
    <SensorCard
      title="Acelerómetro"
      value={currentValue}
      unit="m/s²"
      color="#22c55e"
      isConnected={isConnected}
    >
      <ResponsiveContainer width="100%" height={250}>
        <LineChart data={data}>
          <CartesianGrid strokeDasharray="3 3" stroke="#333" />
          <XAxis
            dataKey="time"
            stroke="#888"
            fontSize={12}
            tickCount={6}
          />
          <YAxis stroke="#888" fontSize={12} />
          <Tooltip
            contentStyle={{ backgroundColor: '#1a1a2e', border: '1px solid #333' }}
            labelStyle={{ color: '#e2e8f0' }}
          />
          <Legend />
          <Line type="monotone" dataKey="x" stroke="#ef4444" strokeWidth={1.5} dot={false} isAnimationActive={false} />
          <Line type="monotone" dataKey="y" stroke="#3b82f6" strokeWidth={1.5} dot={false} isAnimationActive={false} />
          <Line type="monotone" dataKey="z" stroke="#22c55e" strokeWidth={1.5} dot={false} isAnimationActive={false} />
        </LineChart>
      </ResponsiveContainer>
    </SensorCard>
  )
}
