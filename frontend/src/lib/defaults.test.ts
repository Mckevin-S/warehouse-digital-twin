import { DEFAULT_PARAMETERS, validateParameters } from './defaults';

describe('validateParameters', () => {
  it("accepte l'entrepôt de référence", () => {
    expect(validateParameters(DEFAULT_PARAMETERS)).toEqual([]);
  });

  it('signale chaque incohérence', () => {
    expect(
      validateParameters({ ...DEFAULT_PARAMETERS, docks: 0, initialStock: 700, palletsPerTruckMin: 30, palletsPerTruckMax: 20 }),
    ).toEqual([
      'Il faut au moins un quai.',
      'Le stock initial doit être compris entre 0 et la capacité de stockage.',
      'Les palettes par camion doivent vérifier 1 ≤ minimum ≤ maximum.',
    ]);
  });

  it('signale un champ vide', () => {
    expect(validateParameters({ ...DEFAULT_PARAMETERS, seed: Number.NaN })).toContain(
      'Tous les champs doivent être renseignés.',
    );
  });
});
