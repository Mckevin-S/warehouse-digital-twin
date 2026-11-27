import type { Kpis, RunDetail, Scenario, TimelinePoint } from '../api/types';
import { DEFAULT_PARAMETERS } from '../lib/defaults';

export const kpis: Kpis = {
  trucksArrived: 36,
  trucksUnloaded: 35,
  trucksWaitingAtEnd: 1,
  averageTruckWaitMinutes: 12.4,
  p95TruckWaitMinutes: 48,
  maxTruckWaitMinutes: 75.5,
  dockUtilization: 0.4621,
  palletsReceived: 620,
  palletsRefused: 0,
  averageStock: 214.3,
  maxStock: 298,
  finalStock: 190,
  ordersReceived: 121,
  ordersShipped: 118,
  ordersBacklogAtEnd: 2,
  palletsShipped: 410,
  averageOrderLeadTimeMinutes: 34.2,
  p95OrderLeadTimeMinutes: 92,
  pickerUtilization: 0.712,
  serviceLevel: 0.983,
};

export const scenario: Scenario = {
  id: 'a1b2c3d4-0000-0000-0000-000000000001',
  name: 'Journée de référence',
  description: 'Une journée ordinaire.',
  parameters: DEFAULT_PARAMETERS,
  createdAt: '2026-11-27T08:00:00Z',
};

export const timeline: TimelinePoint[] = [
  { minute: 0, stock: 200, trucksWaiting: 0, busyDocks: 0, ordersBacklog: 0, busyPickers: 0 },
  { minute: 15, stock: 196, trucksWaiting: 0, busyDocks: 1, ordersBacklog: 1, busyPickers: 2 },
  { minute: 30, stock: 230, trucksWaiting: 2, busyDocks: 3, ordersBacklog: 5, busyPickers: 4 },
];

export const run: RunDetail = {
  id: 'run-1',
  scenarioId: scenario.id,
  scenarioName: scenario.name,
  executedAt: '2026-11-27T09:00:00Z',
  computeMillis: 12,
  processedEvents: 8123,
  parameters: DEFAULT_PARAMETERS,
  kpis,
  timeline,
};

/** Remplace fetch par une table de réponses, indexée par « MÉTHODE chemin ». */
export function mockFetch(routes: Record<string, { status?: number; body?: unknown }>) {
  const calls: { method: string; url: string; body?: string }[] = [];
  const fetchMock = vi.fn(async (url: string, init?: RequestInit) => {
    const method = init?.method ?? 'GET';
    calls.push({ method, url, body: init?.body as string | undefined });
    const route = routes[`${method} ${url}`];
    if (!route) return new Response(JSON.stringify({ errors: [`Route non simulée : ${method} ${url}`] }), { status: 404 });
    const status = route.status ?? 200;
    return new Response(status === 204 ? null : JSON.stringify(route.body), { status });
  });
  vi.stubGlobal('fetch', fetchMock);
  return calls;
}
