export interface SensorReading {
  id: string
  device_id: string
  sensor_type: 'heart_rate' | 'spo2' | 'accelerometer'
  hr_bpm: number | null
  hr_ibi: number | null
  hr_status: string | null
  spo2_value: number | null
  spo2_status: string | null
  accel_x: number | null
  accel_y: number | null
  accel_z: number | null
  recorded_at: string
  created_at: string
}
