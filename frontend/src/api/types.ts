export interface ScenarioParameters {
  durationHours: number;
  docks: number;
  storageCapacity: number;
  initialStock: number;
  pickers: number;
  truckInterarrivalMinutes: number;
  palletsPerTruckMin: number;
  palletsPerTruckMax: number;
  unloadMinutesPerPallet: number;
  orderInterarrivalMinutes: number;
  palletsPerOrderMin: number;
  palletsPerOrderMax: number;
  pickMinutesPerPallet: number;
  seed: number;
}

export interface Scenario {
  id: string;
  name: string;
  description: string;
  parameters: ScenarioParameters;
  createdAt: string;
}

export interface ScenarioInput {
  name: string;
  description: string;
  parameters: ScenarioParameters;
}

export interface Kpis {
  trucksArrived: number;
  trucksUnloaded: number;
  trucksWaitingAtEnd: number;
  averageTruckWaitMinutes: number;
  p95TruckWaitMinutes: number;
  maxTruckWaitMinutes: number;
  dockUtilization: number;
  palletsReceived: number;
  palletsRefused: number;
  averageStock: number;
  maxStock: number;
  finalStock: number;
  ordersReceived: number;
  ordersShipped: number;
  ordersBacklogAtEnd: number;
  palletsShipped: number;
  averageOrderLeadTimeMinutes: number;
  p95OrderLeadTimeMinutes: number;
  pickerUtilization: number;
  serviceLevel: number;
}

export interface TimelinePoint {
  minute: number;
  stock: number;
  trucksWaiting: number;
  busyDocks: number;
  ordersBacklog: number;
  busyPickers: number;
}

export interface RunSummary {
  id: string;
  scenarioId: string;
  scenarioName: string;
  executedAt: string;
  seed: number;
  kpis: Kpis;
}

export interface RunDetail {
  id: string;
  scenarioId: string;
  scenarioName: string;
  executedAt: string;
  computeMillis: number;
  processedEvents: number;
  parameters: ScenarioParameters;
  kpis: Kpis;
  timeline: TimelinePoint[];
}

export type Verdict = 'IMPROVED' | 'WORSENED' | 'UNCHANGED' | 'CHANGED';

export interface Difference {
  key: string;
  label: string;
  unit: string;
  a: number;
  b: number;
  delta: number;
  verdict: Verdict;
}
