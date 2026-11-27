import { useState, type FormEvent } from 'react';
import type { ScenarioInput, ScenarioParameters } from '../api/types';
import { validateParameters } from '../lib/defaults';
import { perHour } from '../lib/format';
import { ErrorAlert } from './ErrorAlert';

interface Props {
  initial: ScenarioInput;
  submitLabel: string;
  onSubmit: (input: ScenarioInput) => Promise<void>;
  serverErrors?: string[];
}

type Key = keyof ScenarioParameters;

interface FieldDef {
  key: Key;
  label: string;
  hint?: (p: ScenarioParameters) => string;
  step?: string;
  min?: number;
}

const GROUPS: { legend: string; fields: FieldDef[] }[] = [
  {
    legend: 'Entrepôt',
    fields: [
      { key: 'docks', label: 'Quais de déchargement', min: 1 },
      { key: 'pickers', label: 'Préparateurs de commandes', min: 1 },
      { key: 'storageCapacity', label: 'Capacité de stockage (palettes)', min: 1 },
      { key: 'initialStock', label: 'Stock au démarrage (palettes)', min: 0 },
    ],
  },
  {
    legend: 'Réception des camions',
    fields: [
      {
        key: 'truckInterarrivalMinutes',
        label: 'Minutes entre deux camions (moyenne)',
        step: '0.1',
        hint: (p) => `soit ${perHour(p.truckInterarrivalMinutes)} camion(s) par heure`,
      },
      { key: 'palletsPerTruckMin', label: 'Palettes par camion, minimum', min: 1 },
      { key: 'palletsPerTruckMax', label: 'Palettes par camion, maximum', min: 1 },
      { key: 'unloadMinutesPerPallet', label: 'Minutes de déchargement par palette', step: '0.1' },
    ],
  },
  {
    legend: 'Préparation des commandes',
    fields: [
      {
        key: 'orderInterarrivalMinutes',
        label: 'Minutes entre deux commandes (moyenne)',
        step: '0.1',
        hint: (p) => `soit ${perHour(p.orderInterarrivalMinutes)} commande(s) par heure`,
      },
      { key: 'palletsPerOrderMin', label: 'Palettes par commande, minimum', min: 1 },
      { key: 'palletsPerOrderMax', label: 'Palettes par commande, maximum', min: 1 },
      { key: 'pickMinutesPerPallet', label: 'Minutes de préparation par palette', step: '0.1' },
    ],
  },
  {
    legend: 'Simulation',
    fields: [
      { key: 'durationHours', label: 'Durée simulée (heures)', min: 1 },
      {
        key: 'seed',
        label: 'Graine aléatoire',
        hint: () => 'même graine, mêmes paramètres : même résultat',
      },
    ],
  },
];

export function ScenarioForm({ initial, submitLabel, onSubmit, serverErrors }: Props) {
  const [name, setName] = useState(initial.name);
  const [description, setDescription] = useState(initial.description);
  const [parameters, setParameters] = useState<ScenarioParameters>(initial.parameters);
  const [localErrors, setLocalErrors] = useState<string[]>();
  const [submitting, setSubmitting] = useState(false);

  const setParameter = (key: Key, raw: string) =>
    setParameters((p) => ({ ...p, [key]: raw === '' ? Number.NaN : Number(raw) }));

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    const errors = [...(name.trim() ? [] : ['Le nom est obligatoire.']), ...validateParameters(parameters)];
    setLocalErrors(errors);
    if (errors.length > 0) return;
    setSubmitting(true);
    try {
      await onSubmit({ name: name.trim(), description: description.trim(), parameters });
    } finally {
      setSubmitting(false);
    }
  }

  const errors = localErrors && localErrors.length > 0 ? localErrors : serverErrors;

  return (
    <form className="form panel" onSubmit={handleSubmit} noValidate>
      <ErrorAlert title="Le scénario n'est pas valide" errors={errors} />
      <fieldset>
        <legend>Identité</legend>
        <div className="field">
          <label htmlFor="name">Nom du scénario</label>
          <input id="name" value={name} maxLength={80} onChange={(e) => setName(e.target.value)} required />
        </div>
        <div className="field" style={{ gridColumn: '1 / -1' }}>
          <label htmlFor="description">Description</label>
          <textarea
            id="description"
            value={description}
            maxLength={500}
            onChange={(e) => setDescription(e.target.value)}
          />
        </div>
      </fieldset>
      {GROUPS.map((group) => (
        <fieldset key={group.legend}>
          <legend>{group.legend}</legend>
          {group.fields.map((f) => (
            <div className="field" key={f.key}>
              <label htmlFor={f.key}>{f.label}</label>
              <input
                id={f.key}
                type="number"
                inputMode="decimal"
                step={f.step ?? '1'}
                min={f.min}
                value={Number.isNaN(parameters[f.key]) ? '' : parameters[f.key]}
                onChange={(e) => setParameter(f.key, e.target.value)}
              />
              {f.hint && Number.isFinite(parameters[f.key]) && parameters[f.key] > 0 && (
                <span className="hint">{f.hint(parameters)}</span>
              )}
            </div>
          ))}
        </fieldset>
      ))}
      <div className="button-row">
        <button className="button primary" type="submit" disabled={submitting}>
          {submitting ? 'Enregistrement…' : submitLabel}
        </button>
      </div>
    </form>
  );
}
