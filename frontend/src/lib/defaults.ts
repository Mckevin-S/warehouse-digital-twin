import type { ScenarioParameters } from '../api/types';

/** Entrepôt de référence proposé à la création d'un scénario. */
export const DEFAULT_PARAMETERS: ScenarioParameters = {
  durationHours: 24,
  docks: 3,
  storageCapacity: 600,
  initialStock: 200,
  pickers: 4,
  truckInterarrivalMinutes: 40,
  palletsPerTruckMin: 10,
  palletsPerTruckMax: 26,
  unloadMinutesPerPallet: 2.5,
  orderInterarrivalMinutes: 12,
  palletsPerOrderMin: 1,
  palletsPerOrderMax: 6,
  pickMinutesPerPallet: 6,
  seed: 2027,
};

/** Vérifications immédiates, avant l'envoi ; le serveur reste la référence. */
export function validateParameters(p: ScenarioParameters): string[] {
  const errors: string[] = [];
  const isNumber = (v: number) => Number.isFinite(v);
  if (Object.values(p).some((v) => !isNumber(v))) errors.push('Tous les champs doivent être renseignés.');
  if (p.durationHours < 1 || p.durationHours > 720) errors.push('La durée doit être comprise entre 1 et 720 heures.');
  if (p.docks < 1) errors.push('Il faut au moins un quai.');
  if (p.pickers < 1) errors.push('Il faut au moins un préparateur.');
  if (p.initialStock < 0 || p.initialStock > p.storageCapacity)
    errors.push('Le stock initial doit être compris entre 0 et la capacité de stockage.');
  if (p.palletsPerTruckMin < 1 || p.palletsPerTruckMax < p.palletsPerTruckMin)
    errors.push('Les palettes par camion doivent vérifier 1 ≤ minimum ≤ maximum.');
  if (p.palletsPerOrderMin < 1 || p.palletsPerOrderMax < p.palletsPerOrderMin)
    errors.push('Les palettes par commande doivent vérifier 1 ≤ minimum ≤ maximum.');
  return errors;
}
