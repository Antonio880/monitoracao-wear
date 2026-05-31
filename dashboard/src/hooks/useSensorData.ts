import { useEffect, useState, useCallback } from 'react'
import { supabase } from '../lib/supabase'
import type { SensorReading } from '../types/sensor'

const MAX_POINTS = 200

export function useSensorData(sensorType: SensorReading['sensor_type']) {
  const [readings, setReadings] = useState<SensorReading[]>([])
  const [isConnected, setIsConnected] = useState(false)

  const addReading = useCallback((reading: SensorReading) => {
    setReadings(prev => {
      const next = [...prev, reading]
      return next.length > MAX_POINTS ? next.slice(-MAX_POINTS) : next
    })
  }, [])

  useEffect(() => {
    const fetchInitial = async () => {
      const { data, error } = await supabase
        .from('sensor_readings')
        .select('*')
        .eq('sensor_type', sensorType)
        .order('recorded_at', { ascending: false })
        .limit(100)

      if (!error && data) {
        setReadings(data.reverse())
      }
    }

    fetchInitial()

    const channel = supabase
      .channel(`sensor-${sensorType}`)
      .on(
        'postgres_changes',
        {
          event: 'INSERT',
          schema: 'public',
          table: 'sensor_readings',
          filter: `sensor_type=eq.${sensorType}`,
        },
        (payload) => {
          addReading(payload.new as SensorReading)
        }
      )
      .subscribe((status) => {
        setIsConnected(status === 'SUBSCRIBED')
      })

    return () => {
      supabase.removeChannel(channel)
    }
  }, [sensorType, addReading])

  const latest = readings.length > 0 ? readings[readings.length - 1] : null

  return { readings, latest, isConnected }
}
