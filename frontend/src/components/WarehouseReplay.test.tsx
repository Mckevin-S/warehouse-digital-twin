import { act, fireEvent, render, screen } from '@testing-library/react';
import { DEFAULT_PARAMETERS } from '../lib/defaults';
import { timeline } from '../test/fixtures';
import { WarehouseReplay } from './WarehouseReplay';

describe('WarehouseReplay', () => {
  it("montre l'état de l'entrepôt à l'instant choisi avec le curseur", () => {
    render(<WarehouseReplay timeline={timeline} parameters={DEFAULT_PARAMETERS} />);
    expect(screen.getByText('J1 00:00')).toBeInTheDocument();
    expect(screen.getByText('0 quai(s) occupé(s) sur 3')).toBeInTheDocument();

    fireEvent.change(screen.getByLabelText('Instant'), { target: { value: '2' } });

    expect(screen.getByText('J1 00:30')).toBeInTheDocument();
    expect(screen.getByText('3 quai(s) occupé(s) sur 3')).toBeInTheDocument();
    expect(screen.getByText("2 camion(s) en attente d'un quai")).toBeInTheDocument();
    expect(screen.getByText('230 palettes sur 600 (38 %)')).toBeInTheDocument();
    expect(screen.getByRole('meter', { name: 'Remplissage du stock' })).toHaveAttribute('aria-valuenow', '230');
    expect(screen.getByText('5 commande(s) en attente')).toBeInTheDocument();
  });

  it('avance tout seul pendant la lecture puis s’arrête à la fin', () => {
    vi.useFakeTimers();
    render(<WarehouseReplay timeline={timeline} parameters={DEFAULT_PARAMETERS} />);

    fireEvent.click(screen.getByRole('button', { name: 'Lancer la lecture' }));
    act(() => vi.advanceTimersByTime(1000));

    expect(screen.getByText('J1 00:30')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Rejouer depuis le début' })).toBeInTheDocument();
    vi.useRealTimers();
  });

  it('indique quand il n’y a aucun relevé', () => {
    render(<WarehouseReplay timeline={[]} parameters={DEFAULT_PARAMETERS} />);
    expect(screen.getByText('Aucun relevé pour cette exécution.')).toBeInTheDocument();
  });
});
