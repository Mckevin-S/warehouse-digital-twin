import { CartesianGrid, Legend, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import type { TimelinePoint } from '../api/types';
import { formatSimTime } from '../lib/format';

const SLATE = '#2f4858';
const SAFETY = '#c99700';
const GREY = '#7d8b92';

export function TimelineCharts({ timeline, storageCapacity }: { timeline: TimelinePoint[]; storageCapacity: number }) {
  const ticks = timeline.filter((p) => p.minute % 240 === 0).map((p) => p.minute);
  const common = {
    data: timeline,
    margin: { top: 8, right: 16, bottom: 4, left: 0 },
  };
  const xAxis = <XAxis dataKey="minute" ticks={ticks} tickFormatter={formatSimTime} fontSize={12} />;
  const tooltip = <Tooltip labelFormatter={(m) => formatSimTime(Number(m))} />;

  return (
    <section className="charts" aria-label="Évolution au cours de la simulation">
      <div className="chart panel">
        <h3>Stock (palettes)</h3>
        <ResponsiveContainer width="100%" height={240}>
          <LineChart {...common}>
            <CartesianGrid stroke="#e3e7e5" vertical={false} />
            {xAxis}
            <YAxis domain={[0, storageCapacity]} fontSize={12} width={44} />
            {tooltip}
            <Line type="stepAfter" dataKey="stock" name="Stock" stroke={SLATE} strokeWidth={2} dot={false} isAnimationActive={false} />
          </LineChart>
        </ResponsiveContainer>
      </div>
      <div className="chart panel">
        <h3>Files d'attente</h3>
        <ResponsiveContainer width="100%" height={240}>
          <LineChart {...common}>
            <CartesianGrid stroke="#e3e7e5" vertical={false} />
            {xAxis}
            <YAxis allowDecimals={false} fontSize={12} width={44} />
            {tooltip}
            <Legend verticalAlign="top" height={28} />
            <Line type="stepAfter" dataKey="trucksWaiting" name="Camions en attente" stroke={SAFETY} strokeWidth={2} dot={false} isAnimationActive={false} />
            <Line type="stepAfter" dataKey="ordersBacklog" name="Commandes en attente" stroke={GREY} strokeWidth={2} dot={false} isAnimationActive={false} />
          </LineChart>
        </ResponsiveContainer>
      </div>
    </section>
  );
}
