import { Link, useSearchParams } from 'react-router-dom';
import { api } from '../api/client';
import { ComparisonTable } from '../components/ComparisonTable';
import { ErrorAlert } from '../components/ErrorAlert';
import { formatDateTime } from '../lib/format';
import { useAsync } from '../lib/useAsync';

export function ComparePage() {
  const [params] = useSearchParams();
  const reference = params.get('reference') ?? '';
  const variant = params.get('variant') ?? '';
  const { data, errors } = useAsync(
    () => Promise.all([api.run(reference), api.run(variant), api.compare(reference, variant)]),
    [reference, variant],
  );

  if (!reference || !variant) {
    return <ErrorAlert title="Comparaison incomplète" errors={['Choisissez une référence et une variante à comparer.']} />;
  }
  if (errors) return <ErrorAlert title="Comparaison impossible" errors={errors} />;
  if (!data) return <p className="empty">Calcul de la comparaison…</p>;
  const [a, b, differences] = data;

  return (
    <>
      <div className="page-head">
        <div>
          <h1>Comparaison</h1>
          <p>
            <Link to={`/executions/${a.id}`}>{a.scenarioName}</Link> face à{' '}
            <Link to={`/executions/${b.id}`}>{b.scenarioName}</Link>
          </p>
        </div>
        <Link className="button" to={`/comparer?reference=${b.id}&variant=${a.id}`}>
          Inverser référence et variante
        </Link>
      </div>
      <ComparisonTable
        differences={differences}
        referenceLabel={`${a.scenarioName} (${formatDateTime(a.executedAt)})`}
        variantLabel={`${b.scenarioName} (${formatDateTime(b.executedAt)})`}
      />
    </>
  );
}
