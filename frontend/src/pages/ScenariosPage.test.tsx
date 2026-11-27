import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { mockFetch, scenario } from '../test/fixtures';
import { ScenariosPage } from './ScenariosPage';

afterEach(() => vi.unstubAllGlobals());

describe('ScenariosPage', () => {
  it('liste les scénarios avec leurs caractéristiques', async () => {
    mockFetch({ 'GET /api/scenarios': { body: [scenario] } });
    render(
      <MemoryRouter>
        <ScenariosPage />
      </MemoryRouter>,
    );

    expect(await screen.findByRole('link', { name: 'Journée de référence' })).toHaveAttribute('href', `/scenarios/${scenario.id}`);
    expect(screen.getByText('quais').parentElement).toHaveTextContent('3 quais');
    expect(screen.getByText('commande(s)/h').parentElement).toHaveTextContent('5 commande(s)/h');
  });

  it('invite à créer un scénario quand la liste est vide', async () => {
    mockFetch({ 'GET /api/scenarios': { body: [] } });
    render(
      <MemoryRouter>
        <ScenariosPage />
      </MemoryRouter>,
    );
    expect(await screen.findByText(/Aucun scénario pour l'instant/)).toBeInTheDocument();
  });

  it("affiche l'erreur quand l'API ne répond pas", async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new TypeError('Failed to fetch')));
    render(
      <MemoryRouter>
        <ScenariosPage />
      </MemoryRouter>,
    );
    expect(await screen.findByRole('alert')).toHaveTextContent("Le serveur ne répond pas.");
  });
});
