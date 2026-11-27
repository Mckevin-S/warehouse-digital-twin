import { render, screen, within } from '@testing-library/react';
import type { Difference } from '../api/types';
import { ComparisonTable } from './ComparisonTable';

const differences: Difference[] = [
  { key: 'averageTruckWaitMinutes', label: 'Attente moyenne des camions', unit: 'min', a: 20, b: 12.5, delta: -7.5, verdict: 'IMPROVED' },
  { key: 'serviceLevel', label: 'Taux de service (≤ 4 h)', unit: '%', a: 92, b: 88, delta: -4, verdict: 'WORSENED' },
  { key: 'palletsRefused', label: 'Palettes refusées', unit: 'palettes', a: 0, b: 0, delta: 0, verdict: 'UNCHANGED' },
  { key: 'dockUtilization', label: 'Occupation des quais', unit: '%', a: 81, b: 62, delta: -19, verdict: 'CHANGED' },
];

describe('ComparisonTable', () => {
  it('résume les écarts et donne un verdict par indicateur', () => {
    render(<ComparisonTable differences={differences} referenceLabel="Pic" variantLabel="Pic avec renforts" />);

    expect(screen.getByText(/améliore/)).toHaveTextContent('la variante améliore 1 indicateur(s) et en dégrade 1');
    const row = screen.getByRole('row', { name: /Attente moyenne des camions/ });
    expect(within(row).getByText('Amélioré')).toBeInTheDocument();
    expect(within(row).getByText(/−7,5 min/)).toBeInTheDocument();
    expect(within(screen.getByRole('row', { name: /Taux de service/ })).getByText('Dégradé')).toBeInTheDocument();
    expect(within(screen.getByRole('row', { name: /Palettes refusées/ })).getByText('Inchangé')).toBeInTheDocument();
    expect(within(screen.getByRole('row', { name: /Occupation des quais/ })).getByText('Variation')).toBeInTheDocument();
  });
});
