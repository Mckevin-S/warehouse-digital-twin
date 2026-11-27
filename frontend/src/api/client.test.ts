import { mockFetch, scenario } from '../test/fixtures';
import { ApiError, api } from './client';

afterEach(() => vi.unstubAllGlobals());

describe('client API', () => {
  it('renvoie le corps JSON en cas de succès', async () => {
    mockFetch({ 'GET /api/scenarios': { body: [scenario] } });
    await expect(api.scenarios()).resolves.toEqual([scenario]);
  });

  it("transforme une réponse d'erreur en ApiError avec la liste du serveur", async () => {
    mockFetch({ 'POST /api/scenarios': { status: 400, body: { errors: ['Il faut au moins un quai.'] } } });
    const error = await api.createScenario({ name: 'x', description: '', parameters: scenario.parameters }).catch((e) => e);
    expect(error).toBeInstanceOf(ApiError);
    expect(error.status).toBe(400);
    expect(error.errors).toEqual(['Il faut au moins un quai.']);
  });

  it('accepte une suppression sans corps (204)', async () => {
    const calls = mockFetch({ [`DELETE /api/scenarios/${scenario.id}`]: { status: 204 } });
    await expect(api.deleteScenario(scenario.id)).resolves.toBeUndefined();
    expect(calls[0].method).toBe('DELETE');
  });

  it('explique quand le serveur ne répond pas', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new TypeError('Failed to fetch')));
    await expect(api.scenarios()).rejects.toMatchObject({ status: 0 });
  });
});
