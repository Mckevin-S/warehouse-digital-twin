import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { DEFAULT_PARAMETERS } from '../lib/defaults';
import { ScenarioForm } from './ScenarioForm';

const initial = { name: '', description: '', parameters: DEFAULT_PARAMETERS };

describe('ScenarioForm', () => {
  it('envoie un scénario complet avec des valeurs numériques', async () => {
    const onSubmit = vi.fn().mockResolvedValue(undefined);
    render(<ScenarioForm initial={initial} submitLabel="Créer le scénario" onSubmit={onSubmit} />);

    await userEvent.type(screen.getByLabelText('Nom du scénario'), '  Pic de Noël ');
    const docks = screen.getByLabelText('Quais de déchargement');
    await userEvent.clear(docks);
    await userEvent.type(docks, '5');
    await userEvent.click(screen.getByRole('button', { name: 'Créer le scénario' }));

    expect(onSubmit).toHaveBeenCalledWith({
      name: 'Pic de Noël',
      description: '',
      parameters: { ...DEFAULT_PARAMETERS, docks: 5 },
    });
  });

  it("bloque l'envoi et liste les erreurs quand le formulaire est incohérent", async () => {
    const onSubmit = vi.fn();
    render(<ScenarioForm initial={initial} submitLabel="Créer le scénario" onSubmit={onSubmit} />);

    await userEvent.clear(screen.getByLabelText('Préparateurs de commandes'));
    await userEvent.click(screen.getByRole('button', { name: 'Créer le scénario' }));

    const alert = screen.getByRole('alert');
    expect(alert).toHaveTextContent('Le nom est obligatoire.');
    expect(alert).toHaveTextContent('Tous les champs doivent être renseignés.');
    expect(onSubmit).not.toHaveBeenCalled();
  });

  it('affiche le débit horaire correspondant au temps entre deux camions', () => {
    render(<ScenarioForm initial={initial} submitLabel="Créer" onSubmit={vi.fn()} />);
    expect(screen.getByText('soit 1,5 camion(s) par heure')).toBeInTheDocument();
  });

  it('affiche les erreurs renvoyées par le serveur', () => {
    render(
      <ScenarioForm initial={initial} submitLabel="Créer" onSubmit={vi.fn()} serverErrors={['Un scénario nommé « A » existe déjà.']} />,
    );
    expect(screen.getByRole('alert')).toHaveTextContent('Un scénario nommé « A » existe déjà.');
  });
});
