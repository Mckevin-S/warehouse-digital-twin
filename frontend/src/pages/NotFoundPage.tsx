import { Link } from 'react-router-dom';

export function NotFoundPage() {
  return (
    <div className="panel">
      <h1>Page introuvable</h1>
      <p style={{ margin: '0.75rem 0 1.25rem' }}>Cette adresse ne correspond à aucune page de Quai 7.</p>
      <Link className="button" to="/">
        Revenir aux scénarios
      </Link>
    </div>
  );
}
