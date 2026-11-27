import { useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { ApiError, api } from '../api/client';
import { ErrorAlert } from '../components/ErrorAlert';
import { formatDateTime, formatMinutes, formatNumber, formatRate, perHour } from '../lib/format';
import { useAsync } from '../lib/useAsync';

export function ScenarioPage() {
  const { id = '' } = useParams();
  const navigate = useNavigate();
  const scenario = useAsync(() => api.scenario(id), [id]);
  const runs = useAsync(() => api.runsOf(id), [id]);
  const [actionErrors, setActionErrors] = useState<string[]>();
  const [running, setRunning] = useState(false);
  const [selected, setSelected] = useState<string[]>([]);

  async function run() {
    setRunning(true);
    setActionErrors(undefined);
    try {
      const result = await api.runScenario(id);
      navigate(`/executions/${result.id}`);
    } catch (e) {
      setActionErrors(e instanceof ApiError ? e.errors : ['Erreur inattendue.']);
      setRunning(false);
    }
  }

  async function remove() {
    if (!scenario.data) return;
    if (!window.confirm(`Supprimer « ${scenario.data.name} » et toutes ses exécutions ?`)) return;
    try {
      await api.deleteScenario(id);
      navigate('/');
    } catch (e) {
      setActionErrors(e instanceof ApiError ? e.errors : ['Erreur inattendue.']);
    }
  }

  function toggle(runId: string) {
    setSelected((s) => (s.includes(runId) ? s.filter((x) => x !== runId) : [...s.slice(-1), runId]));
  }

  if (scenario.errors) return <ErrorAlert title="Scénario introuvable" errors={scenario.errors} />;
  if (!scenario.data) return <p className="empty">Chargement du scénario…</p>;
  const s = scenario.data;
  const p = s.parameters;

  return (
    <>
      <div className="page-head">
        <div>
          <p className="meta">
            <Link to="/">Scénarios</Link> / {s.name}
          </p>
          <h1>{s.name}</h1>
          {s.description && <p>{s.description}</p>}
        </div>
        <div className="button-row">
          <button className="button primary" type="button" onClick={run} disabled={running}>
            {running ? 'Simulation en cours…' : 'Lancer la simulation'}
          </button>
          <Link className="button" to={`/scenarios/${id}/modifier`}>
            Modifier
          </Link>
          <button className="button danger" type="button" onClick={remove}>
            Supprimer
          </button>
        </div>
      </div>
      <ErrorAlert errors={actionErrors} />

      <section className="panel" aria-labelledby="params-title">
        <h2 id="params-title">Paramètres</h2>
        <div className="table-wrap">
          <table>
            <tbody>
              <tr>
                <th scope="row">Entrepôt</th>
                <td>
                  {p.docks} quais, {p.pickers} préparateurs, {formatNumber(p.storageCapacity)} palettes de capacité,{' '}
                  {formatNumber(p.initialStock)} en stock au démarrage
                </td>
              </tr>
              <tr>
                <th scope="row">Réception</th>
                <td>
                  un camion toutes les {formatNumber(p.truckInterarrivalMinutes)} min en moyenne ({perHour(p.truckInterarrivalMinutes)}/h),{' '}
                  {p.palletsPerTruckMin} à {p.palletsPerTruckMax} palettes, {formatNumber(p.unloadMinutesPerPallet)} min par palette
                </td>
              </tr>
              <tr>
                <th scope="row">Expédition</th>
                <td>
                  une commande toutes les {formatNumber(p.orderInterarrivalMinutes)} min en moyenne ({perHour(p.orderInterarrivalMinutes)}/h),{' '}
                  {p.palletsPerOrderMin} à {p.palletsPerOrderMax} palettes, {formatNumber(p.pickMinutesPerPallet)} min par palette
                </td>
              </tr>
              <tr>
                <th scope="row">Simulation</th>
                <td>
                  {p.durationHours} h, graine {p.seed}
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      <section className="panel" aria-labelledby="runs-title">
        <div className="page-head">
          <div>
            <h2 id="runs-title">Exécutions</h2>
            <p>Cochez deux exécutions pour les comparer. Pour comparer avec un autre scénario, passez par la page d'une exécution.</p>
          </div>
          <button
            type="button"
            className="button"
            disabled={selected.length !== 2}
            onClick={() => navigate(`/comparer?reference=${selected[0]}&variant=${selected[1]}`)}
          >
            Comparer la sélection
          </button>
        </div>
        <ErrorAlert errors={runs.errors} />
        {runs.data && runs.data.length === 0 && (
          <p className="empty">Ce scénario n'a pas encore été exécuté. Lancez la simulation pour obtenir ses indicateurs.</p>
        )}
        {runs.data && runs.data.length > 0 && (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th scope="col">
                    <span className="meta">Comparer</span>
                  </th>
                  <th scope="col">Exécutée le</th>
                  <th scope="col" className="num">Taux de service</th>
                  <th scope="col" className="num">Attente camions</th>
                  <th scope="col" className="num">Délai commande</th>
                  <th scope="col" className="num">Palettes refusées</th>
                  <th scope="col" />
                </tr>
              </thead>
              <tbody>
                {runs.data.map((r) => (
                  <tr key={r.id}>
                    <td>
                      <input
                        type="checkbox"
                        aria-label={`Sélectionner l'exécution du ${formatDateTime(r.executedAt)}`}
                        checked={selected.includes(r.id)}
                        onChange={() => toggle(r.id)}
                        style={{ width: 'auto' }}
                      />
                    </td>
                    <td>{formatDateTime(r.executedAt)}</td>
                    <td className="num">{formatRate(r.kpis.serviceLevel)}</td>
                    <td className="num">{formatMinutes(r.kpis.averageTruckWaitMinutes)}</td>
                    <td className="num">{formatMinutes(r.kpis.averageOrderLeadTimeMinutes)}</td>
                    <td className="num">{formatNumber(r.kpis.palletsRefused)}</td>
                    <td>
                      <Link to={`/executions/${r.id}`}>Voir le détail</Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </>
  );
}
