import type { Difference, Verdict } from '../api/types';
import { formatDelta, formatNumber } from '../lib/format';

const VERDICT_LABEL: Record<Verdict, string> = {
  IMPROVED: 'Amélioré',
  WORSENED: 'Dégradé',
  UNCHANGED: 'Inchangé',
  CHANGED: 'Variation',
};

interface Props {
  differences: Difference[];
  referenceLabel: string;
  variantLabel: string;
}

export function ComparisonTable({ differences, referenceLabel, variantLabel }: Props) {
  const improved = differences.filter((d) => d.verdict === 'IMPROVED').length;
  const worsened = differences.filter((d) => d.verdict === 'WORSENED').length;
  return (
    <div className="panel">
      <p>
        Par rapport à la référence, la variante améliore <strong>{improved}</strong> indicateur(s) et en dégrade{' '}
        <strong>{worsened}</strong>.
      </p>
      <div className="table-wrap">
        <table>
          <caption className="meta" style={{ textAlign: 'left', padding: '0.75rem 0' }}>
            Référence : {referenceLabel}. Variante : {variantLabel}.
          </caption>
          <thead>
            <tr>
              <th scope="col">Indicateur</th>
              <th scope="col" className="num">Référence</th>
              <th scope="col" className="num">Variante</th>
              <th scope="col" className="num">Écart</th>
              <th scope="col">Verdict</th>
            </tr>
          </thead>
          <tbody>
            {differences.map((d) => (
              <tr key={d.key}>
                <th scope="row">{d.label}</th>
                <td className="num">{formatNumber(d.a)} {d.unit}</td>
                <td className="num">{formatNumber(d.b)} {d.unit}</td>
                <td className="num">{formatDelta(d.delta, d.unit)}</td>
                <td>
                  <span className={`verdict ${d.verdict}`}>{VERDICT_LABEL[d.verdict]}</span>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
