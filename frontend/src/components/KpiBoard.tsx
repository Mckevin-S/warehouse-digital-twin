import type { Kpis } from '../api/types';
import { kpiItems } from '../lib/kpiItems';

export function KpiBoard({ kpis }: { kpis: Kpis }) {
  return (
    <dl className="kpis">
      {kpiItems(kpis).map((item) => (
        <div key={item.label} className={`kpi${item.alerting ? ' alerting' : ''}`}>
          <dt>{item.label}</dt>
          <dd>
            {item.value}
            {item.detail && <span className="detail">{item.detail}</span>}
          </dd>
        </div>
      ))}
    </dl>
  );
}
