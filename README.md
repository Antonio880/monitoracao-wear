# Sistema de Monitorização de Saúde — Wear OS + Dashboard

Sistema ponta-a-ponta para monitorização de dados biométricos: uma aplicação Wear OS recolhe dados de sensores (frequência cardíaca, SpO2, acelerómetro) e envia para o Supabase, onde um dashboard React os exibe em tempo real.

## Arquitetura

```
┌─────────────────┐     HTTP      ┌──────────┐    HTTPS     ┌──────────────┐
│  Wear OS App    │ ──────────▶   │  Proxy   │ ──────────▶  │   Supabase   │
│  (Emulador)     │  10.0.2.2     │  (Node)  │              │  PostgreSQL  │
└─────────────────┘   :3001       └──────────┘              └──────┬───────┘
                                                                   │
                                                          Realtime │ WebSocket
                                                                   │
                                                            ┌──────▼───────┐
                                                            │  Dashboard   │
                                                            │  React       │
                                                            └──────────────┘
```

### Componentes

1. **Wear OS App** (`wear-app/`) — Kotlin + Jetpack Compose para Wear OS
2. **Proxy Local** (`proxy/`) — Node.js, encaminha pedidos do emulador para o Supabase
3. **Dashboard Web** (`dashboard/`) — React + TypeScript + Vite + Recharts
4. **Base de Dados** (`supabase/`) — PostgreSQL no Supabase com Realtime ativado

## Stack Tecnológica

| Componente | Tecnologias |
|-----------|-------------|
| Wear OS App | Kotlin 2.1.20, Jetpack Compose for Wear OS 1.4, supabase-kt 3.1.4, Ktor 3.1.3 |
| Backend | Supabase (PostgreSQL), Row Level Security, Realtime via WebSockets |
| Dashboard | React 18, TypeScript, Vite 5, Recharts 2.15, @supabase/supabase-js 2.49 |
| Proxy | Node.js (http/https nativos) |

## Decisões Técnicas e Justificações

### Tabela única para todos os sensores

Optámos por uma tabela `sensor_readings` com colunas nullable por tipo de sensor (HR, SpO2, acelerómetro) em vez de tabelas separadas. Isto simplifica a subscrição Realtime (um único canal) e reduz a complexidade do schema. O trade-off são colunas null por linha, mas o PostgreSQL lida com nulls de forma eficiente e o índice `(sensor_type, recorded_at DESC)` mantém as queries rápidas.

### FakeSensorProvider em vez do Samsung SDK real

O Samsung Health Sensor SDK **não suporta emuladores**. Quando a app deteta que o SDK não está disponível (via `Class.forName` + try/catch), ativa automaticamente o `FakeSensorProvider`, que gera dados biométricos realistas:
- Frequência cardíaca: 55-110 BPM com variação gradual (1 Hz)
- SpO2: 94-100% (a cada 30 segundos)
- Acelerómetro: valores pequenos simulando repouso (1 Hz)

Esta abordagem foi escolhida porque o SDK Samsung exige um Galaxy Watch físico com o modo de desenvolvedor da Health Platform ativado. Para desenvolvimento e testes, dados simulados permitem validar todo o pipeline.

### Reflexão para carregamento do Samsung SDK

O `SensorManagerService` usa `Class.forName()` e reflexão em vez de imports diretos do Samsung SDK. Isto evita `NoClassDefFoundError` no emulador — se o SDK não estiver disponível, a classe carrega normalmente e faz fallback para dados simulados sem crashar.

### Proxy local para contornar rede do emulador Wear OS

O emulador Wear OS não tem conectividade de rede funcional (DNS não resolve, pacotes ICMP perdem-se). Contudo, consegue alcançar o host via o IP especial `10.0.2.2`. A solução foi criar um proxy Node.js que:
1. Corre no PC do desenvolvedor na porta 3001
2. Recebe pedidos HTTP da app via `http://10.0.2.2:3001`
3. Encaminha para o Supabase via HTTPS, injetando as credenciais (apikey + authorization)

A app usa `android:usesCleartextTraffic="true"` no Manifest para permitir HTTP ao proxy local.

### Downsample do acelerómetro (25 Hz → 1 Hz)

O acelerómetro do Samsung SDK emite a 25 Hz. Enviar todas as amostras sobrecarregaria a rede e o Supabase. O `AccelerometerTracker` agrega 25 amostras e emite a média a cada segundo, reduzindo o volume de dados em 96% sem perda significativa de informação para monitorização de saúde.

### Batch insert com buffer

O `SensorRepository` não envia cada leitura individualmente. Usa um `Channel` como buffer e agrupa até 10 leituras antes de fazer um INSERT em batch, com flush a cada 2 segundos. Isto reduz o número de chamadas HTTP e melhora a eficiência.

### Kotlin 2.1.20 em vez de 1.9.x

A versão inicial do projeto usava Kotlin 1.9.21, mas as dependências modernas (supabase-kt 3.x, Ktor 3.x, kotlinx-coroutines 1.10.x, kotlinx-serialization 1.8.x) exigem Kotlin 2.x. Atualizámos para Kotlin 2.1.20 com o plugin Compose compiler dedicado (`kotlin.plugin.compose`), AGP 8.7.3, e Java 17.

### Sliding window no dashboard (200 pontos)

O hook `useSensorData` mantém no máximo 200 pontos em memória por tipo de sensor. Quando chegam novos dados, os mais antigos são descartados. Isto evita crescimento ilimitado de memória durante sessões longas de monitorização.

### Recharts com `isAnimationActive={false}`

As animações do Recharts foram desativadas nos gráficos em tempo real. Com animações ativas, atualizações frequentes causam stuttering visual e alto uso de CPU. Sem animações, os gráficos atualizam-se instantaneamente.

## Estrutura do Projeto

```
monitoracao-wear/
├── supabase/
│   └── schema.sql              ← Schema SQL (executar no Supabase SQL Editor)
├── proxy/
│   └── server.js               ← Proxy Node.js (emulador → Supabase)
├── wear-app/
│   ├── build.gradle.kts        ← Config Gradle (Kotlin 2.1.20, AGP 8.7.3)
│   ├── settings.gradle.kts
│   └── app/
│       ├── build.gradle.kts    ← Dependências (Compose, supabase-kt, Ktor)
│       ├── libs/               ← Samsung Health Sensor SDK (.aar)
│       └── src/main/
│           ├── AndroidManifest.xml
│           └── java/com/monitoracao/wear/
│               ├── MainActivity.kt         ← Entry point, permissões
│               ├── MainApplication.kt
│               ├── data/
│               │   ├── SensorReading.kt    ← Data class @Serializable
│               │   ├── SupabaseClient.kt   ← Singleton (aponta ao proxy)
│               │   └── SensorRepository.kt ← Buffer + batch insert
│               ├── sensor/
│               │   ├── SensorManagerService.kt  ← Orquestrador SDK + fallback
│               │   ├── FakeSensorProvider.kt     ← Dados simulados (emulador)
│               │   ├── HeartRateTracker.kt       ← HR contínuo
│               │   ├── SpO2Tracker.kt            ← SpO2 on-demand
│               │   └── AccelerometerTracker.kt   ← Accel + downsample
│               └── ui/
│                   ├── WearApp.kt           ← Compose root
│                   ├── SensorScreen.kt      ← UI com ScalingLazyColumn
│                   └── theme/
│                       ├── Color.kt
│                       └── Theme.kt
└── dashboard/
    ├── package.json
    ├── vite.config.ts
    ├── .env                    ← VITE_SUPABASE_URL + VITE_SUPABASE_ANON_KEY
    ├── .env.example
    └── src/
        ├── App.tsx
        ├── App.css
        ├── main.tsx
        ├── lib/
        │   └── supabase.ts     ← Cliente Supabase
        ├── types/
        │   └── sensor.ts       ← Interface SensorReading
        ├── hooks/
        │   └── useSensorData.ts ← Fetch + Realtime + sliding window
        └── components/
            ├── Dashboard.tsx        ← Grid layout
            ├── SensorCard.tsx       ← Card com valor actual
            ├── HeartRateChart.tsx   ← Gráfico HR (vermelho)
            ├── SpO2Chart.tsx        ← Gráfico SpO2 (azul)
            └── AccelerometerChart.tsx ← Gráfico x/y/z

```

## Como Executar

### Pré-requisitos
- Android Studio com emulador Wear OS configurado
- Node.js instalado
- Projeto Supabase criado com o schema aplicado

### 1. Base de Dados
Executar o conteúdo de `supabase/schema.sql` no **Supabase SQL Editor**.

### 2. Proxy Local
```powershell
cd proxy
$env:SUPABASE_URL = "https://SEU_PROJETO.supabase.co"
$env:SUPABASE_ANON_KEY = "SUA_ANON_KEY"
node server.js
```
Deve mostrar: `Proxy a correr em http://0.0.0.0:3001`

### 3. App Wear OS
1. Abrir `wear-app/` no Android Studio
2. File → Sync Project with Gradle Files
3. Iniciar o emulador Wear OS com DNS: no terminal, correr:
   ```
   %LOCALAPPDATA%\Android\Sdk\emulator\emulator.exe -avd Wear_OS_Large_Round -dns-server 8.8.8.8
   ```
4. Run ▶ (Shift+F10) para instalar a app
5. No relógio, carregar em **"Iniciar"**

### 4. Dashboard
```bash
cd dashboard
cp .env.example .env   # editar com as credenciais Supabase
npm install
npm run dev
```
Abrir `http://localhost:5173` no browser.

## Sensores e Dados

| Sensor | Tipo | Frequência | Campos |
|--------|------|-----------|--------|
| Frequência Cardíaca | `heart_rate` | 1 Hz | `hr_bpm`, `hr_ibi`, `hr_status` |
| SpO2 | `spo2` | ~1/30s | `spo2_value`, `spo2_status` |
| Acelerómetro | `accelerometer` | 1 Hz (downsampled de 25 Hz) | `accel_x`, `accel_y`, `accel_z` |

## Notas para Galaxy Watch Físico

Quando usar um Galaxy Watch real em vez do emulador:
1. Ativar o **modo de desenvolvedor** na Health Platform (Configurações → Aplicativos → Plataforma de Saúde → tocar 10 vezes no título)
2. Alterar `SupabaseClient.kt` para apontar diretamente ao Supabase (HTTPS) em vez do proxy
3. Remover `android:usesCleartextTraffic="true"` do Manifest
4. O `SensorManagerService` usará os sensores reais automaticamente em vez do `FakeSensorProvider`
