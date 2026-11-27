import type { Difference, RunDetail, RunSummary, Scenario, ScenarioInput } from './types';

/** Erreur renvoyée par l'API, avec la liste des problèmes en français. */
export class ApiError extends Error {
  constructor(
    readonly status: number,
    readonly errors: string[],
  ) {
    super(errors.join(' '));
  }
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  let response: Response;
  try {
    response = await fetch(path, {
      ...init,
      headers: init?.body ? { 'Content-Type': 'application/json' } : undefined,
    });
  } catch {
    throw new ApiError(0, ["Le serveur ne répond pas. Vérifiez que l'API est démarrée."]);
  }
  if (!response.ok) {
    let errors = [`Erreur ${response.status}.`];
    try {
      const body = await response.json();
      if (Array.isArray(body.errors) && body.errors.length > 0) errors = body.errors;
      else if (typeof body.detail === 'string') errors = [body.detail];
    } catch {
      /* corps vide ou non JSON : on garde le message générique */
    }
    throw new ApiError(response.status, errors);
  }
  return response.status === 204 ? (undefined as T) : ((await response.json()) as T);
}

export const api = {
  scenarios: () => request<Scenario[]>('/api/scenarios'),
  scenario: (id: string) => request<Scenario>(`/api/scenarios/${id}`),
  createScenario: (input: ScenarioInput) =>
    request<Scenario>('/api/scenarios', { method: 'POST', body: JSON.stringify(input) }),
  updateScenario: (id: string, input: ScenarioInput) =>
    request<Scenario>(`/api/scenarios/${id}`, { method: 'PUT', body: JSON.stringify(input) }),
  deleteScenario: (id: string) => request<void>(`/api/scenarios/${id}`, { method: 'DELETE' }),
  runScenario: (id: string) => request<RunDetail>(`/api/scenarios/${id}/runs`, { method: 'POST' }),
  runsOf: (id: string) => request<RunSummary[]>(`/api/scenarios/${id}/runs`),
  run: (id: string) => request<RunDetail>(`/api/runs/${id}`),
  compare: (reference: string, variant: string) =>
    request<Difference[]>(
      `/api/runs/compare?reference=${encodeURIComponent(reference)}&variant=${encodeURIComponent(variant)}`,
    ),
};
