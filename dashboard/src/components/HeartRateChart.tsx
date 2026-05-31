import { LineChart, Line, XAxis, YAxis, CartesianGrid, ResponsiveContainer, Tooltip } from 'recharts'
import { format } from 'date-fns'
import { useSensorData } from '../hooks/useSensorData'
import { SensorCard } from './SensorCard'

const COLOR = '#ef4444'

export function HeartRateChart() {
  const { readings, latest, isConnected } = useSensorData('heart_rate')

  const data = readings.map(r => ({
    time: format(new Date(r.recorded_at), 'HH:mm:ss'),
    bpm: r.hr_bpm,
  }))

  return (
    <SensorCard
      title="Frequência Cardíaca"
      value={latest?.hr_bpm?.toString() ?? '--'}
      unit="BPM"
      color={COLOR}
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
          <YAxis
            domain={[40, 160]}
            stroke="#888"
            fontSize={12}
          />
          <Tooltip
            contentStyle={{ backgroundColor: '#1a1a2e', border: '1px solid #333' }}
            labelStyle={{ color: '#e2e8f0' }}
          />
          <Line
            type="monotone"
            dataKey="bpm"
            stroke={COLOR}
            strokeWidth={2}
            dot={false}
            isAnimationActive={false}
          />
        </LineChart>
      </ResponsiveContainer>
    </SensorCard>
  )
}
