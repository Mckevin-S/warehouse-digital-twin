import { useState, type FormEvent } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { api } from '../api/client';
import { ErrorAlert } from '../components/ErrorAlert';
import { KpiBoard } from '../components/KpiBoard';
import { TimelineCharts } from '../components/TimelineCharts';
import { WarehouseReplay } from '../components/WarehouseReplay';
import { formatDateTime, formatInteger } from '../lib/format';
import { useAsync } from '../lib/useAsync';

export function RunPage() {
  const { id = '' } = useParams();
  const navigate = useNavigate();
  const { data: run, errors } = useAsync(() => api.run(id), [id]);
  const [variant, setVariant] = useState('');

  function compare(event: FormEvent) {
    event.preventDefault();
    const target = variant.trim().split('/').pop();
    if (target) navigate(`/comparer?reference=${id}&variant=${target}`);
  }

  if (errors) return <ErrorAlert title="Exécution introuvable" errors={errors} />;
  if (!run) return <p className="empty">Chargement de l'exécution…</p>;

  return (
    <>
      <div className="page-head">
        <div>
          <p className="meta">
            <Link to="/">Scénarios</Link> / <Link to={`/scenarios/${run.scenarioId}`}>{run.scenarioName}</Link> / exécution
          </p>
          <h1>{run.scenarioName}</h1>
          <p>
            Exécutée le {formatDateTime(run.executedAt)} : {run.parameters.durationHours} h simulées,{' '}
            {formatInteger(run.processedEvents)} événements traités en {formatInteger(run.computeMillis)} ms, graine{' '}
            {run.parameters.seed}.
          </p>
        </div>
      </div>

      <section aria-labelledby="kpi-title">
        <h2 id="kpi-title" style={{ marginBottom: '1rem' }}>
          Indicateurs
        </h2>
        <KpiBoard kpis={run.kpis} />
      </section>

      <WarehouseReplay timeline={run.timeline} parameters={run.parameters} />
      <TimelineCharts timeline={run.timeline} storageCapacity={run.parameters.storageCapacity} />

      <section className="panel" aria-labelledby="compare-title">
        <h2 id="compare-title">Comparer avec une autre exécution</h2>
        <form className="button-row" onSubmit={compare} style={{ marginTop: '1rem' }}>
          <div className="field" style={{ flex: 1, minWidth: '260px' }}>
            <label htmlFor="variant">Identifiant ou lien de l'exécution à comparer</label>
            <input id="variant" value={variant} onChange={(e) => setVariant(e.target.value)} />
          </div>
          <button className="button" type="submit" disabled={!variant.trim()} style={{ alignSelf: 'end' }}>
            Comparer
          </button>
        </form>
      </section>
    </>
  );
}
