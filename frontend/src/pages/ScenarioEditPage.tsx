import { useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { ApiError, api } from '../api/client';
import type { ScenarioInput } from '../api/types';
import { ErrorAlert } from '../components/ErrorAlert';
import { ScenarioForm } from '../components/ScenarioForm';
import { DEFAULT_PARAMETERS } from '../lib/defaults';
import { useAsync } from '../lib/useAsync';

export function ScenarioEditPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [serverErrors, setServerErrors] = useState<string[]>();
  const editing = Boolean(id);
  const { data: scenario, errors, loading } = useAsync(
    () => (id ? api.scenario(id) : Promise.resolve(undefined)),
    [id],
  );

  async function submit(input: ScenarioInput) {
    setServerErrors(undefined);
    try {
      const saved = id ? await api.updateScenario(id, input) : await api.createScenario(input);
      navigate(`/scenarios/${saved.id}`);
    } catch (e) {
      setServerErrors(e instanceof ApiError ? e.errors : ['Erreur inattendue.']);
    }
  }

  if (editing && loading) return <p className="empty">Chargement du scénario…</p>;
  if (editing && errors) return <ErrorAlert title="Scénario introuvable" errors={errors} />;

  const initial: ScenarioInput = scenario
    ? { name: scenario.name, description: scenario.description, parameters: scenario.parameters }
    : { name: '', description: '', parameters: DEFAULT_PARAMETERS };

  return (
    <>
      <div className="page-head">
        <div>
          <h1>{editing ? `Modifier « ${scenario?.name} »` : 'Nouveau scénario'}</h1>
          <p>
            {editing
              ? 'Les exécutions déjà réalisées gardent les paramètres avec lesquels elles ont tourné.'
              : "Les valeurs proposées décrivent un entrepôt de référence : ajustez-les à votre cas."}
          </p>
        </div>
        <Link to={editing ? `/scenarios/${id}` : '/'} className="button">
          Annuler
        </Link>
      </div>
      <ScenarioForm
        key={scenario?.id ?? 'nouveau'}
        initial={initial}
        submitLabel={editing ? 'Enregistrer les modifications' : 'Créer le scénario'}
        onSubmit={submit}
        serverErrors={serverErrors}
      />
    </>
  );
}
