-- ============================================================
-- Schema: Sistema de Monitorização de Saúde
-- Tabela única para leituras de sensores (HR, SpO2, Acelerómetro)
-- ============================================================

CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE sensor_readings (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    device_id TEXT NOT NULL DEFAULT 'emulator-default',
    sensor_type TEXT NOT NULL CHECK (sensor_type IN ('heart_rate', 'spo2', 'accelerometer')),

    -- Heart Rate
    hr_bpm INTEGER,
    hr_ibi INTEGER,
    hr_status TEXT,

    -- SpO2
    spo2_value INTEGER,
    spo2_status TEXT,

    -- Accelerometer
    accel_x REAL,
    accel_y REAL,
    accel_z REAL,

    recorded_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Índices para consultas de séries temporais
CREATE INDEX idx_sensor_readings_type_time
    ON sensor_readings (sensor_type, recorded_at DESC);

CREATE INDEX idx_sensor_readings_device_time
    ON sensor_readings (device_id, recorded_at DESC);

-- Row Level Security
ALTER TABLE sensor_readings ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Allow anonymous insert" ON sensor_readings
    FOR INSERT TO anon WITH CHECK (true);

CREATE POLICY "Allow anonymous select" ON sensor_readings
    FOR SELECT TO anon USING (true);

-- Ativar Realtime
ALTER PUBLICATION supabase_realtime ADD TABLE sensor_readings;
