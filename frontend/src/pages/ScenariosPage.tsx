import { Link } from 'react-router-dom';
import { api } from '../api/client';
import { ErrorAlert } from '../components/ErrorAlert';
import { formatNumber, perHour } from '../lib/format';
import { useAsync } from '../lib/useAsync';

export function ScenariosPage() {
  const { data: scenarios, errors, loading } = useAsync(() => api.scenarios(), []);

  return (
    <>
      <div className="page-head">
        <div>
          <h1>Scénarios</h1>
          <p>Chaque scénario décrit un entrepôt et son activité. Exécutez-le, rejouez la journée, comparez les variantes.</p>
        </div>
        <Link to="/scenarios/nouveau" className="button primary">
          Créer un scénario
        </Link>
      </div>
      <ErrorAlert title="Impossible de charger les scénarios" errors={errors} />
      {loading && !scenarios && <p className="empty">Chargement des scénarios…</p>}
      {scenarios && scenarios.length === 0 && (
        <p className="empty">Aucun scénario pour l'instant. Créez-en un pour lancer votre première simulation.</p>
      )}
      {scenarios && scenarios.length > 0 && (
        <ol className="bays" aria-label="Liste des scénarios">
          {scenarios.map((s, i) => (
            <li key={s.id} className="bay">
              <span className="bay-number" aria-hidden="true">
                {String(i + 1).padStart(2, '0')}
              </span>
              <div>
                <h3>
                  <Link to={`/scenarios/${s.id}`}>{s.name}</Link>
                </h3>
                {s.description && <p>{s.description}</p>}
                <div className="specs">
                  <span>
                    <b>{s.parameters.docks}</b> quais
                  </span>
                  <span>
                    <b>{s.parameters.pickers}</b> préparateurs
                  </span>
                  <span>
                    <b>{perHour(s.parameters.truckInterarrivalMinutes)}</b> camion(s)/h
                  </span>
                  <span>
                    <b>{perHour(s.parameters.orderInterarrivalMinutes)}</b> commande(s)/h
                  </span>
                  <span>
                    <b>{formatNumber(s.parameters.durationHours)}</b> h simulées
                  </span>
                </div>
              </div>
              <Link to={`/scenarios/${s.id}`} className="button">
                Ouvrir
              </Link>
            </li>
          ))}
        </ol>
      )}
    </>
  );
}
