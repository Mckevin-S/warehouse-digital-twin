import { render, screen } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { mockFetch, run } from '../test/fixtures';
import { RunPage } from './RunPage';

afterEach(() => vi.unstubAllGlobals());

class ResizeObserverStub {
  observe() {}
  unobserve() {}
  disconnect() {}
}

describe('RunPage', () => {
  it("affiche les indicateurs, la relecture et l'origine de l'exécution", async () => {
    vi.stubGlobal('ResizeObserver', ResizeObserverStub);
    mockFetch({ 'GET /api/runs/run-1': { body: run } });
    render(
      <MemoryRouter initialEntries={['/executions/run-1']}>
        <Routes>
          <Route path="/executions/:id" element={<RunPage />} />
        </Routes>
      </MemoryRouter>,
    );

    expect(await screen.findByRole('heading', { level: 1, name: 'Journée de référence' })).toBeInTheDocument();
    expect(screen.getByText('Taux de service (expédiées en 4 h ou moins)').nextSibling).toHaveTextContent('98,3');
    expect(screen.getByRole('heading', { name: 'Rejouer la journée' })).toBeInTheDocument();
    expect(screen.getByText(/8\s123 événements traités en 12 ms/)).toBeInTheDocument();
  });
});
