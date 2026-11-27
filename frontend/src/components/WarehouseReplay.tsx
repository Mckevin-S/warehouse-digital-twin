import { useEffect, useState } from 'react';
import type { ScenarioParameters, TimelinePoint } from '../api/types';
import { formatSimTime } from '../lib/format';

interface Props {
  timeline: TimelinePoint[];
  parameters: ScenarioParameters;
}

/** Nombre de pastilles affichées au plus dans une file ; au-delà, un nombre les résume. */
const MAX_TOKENS = 40;

/**
 * Plan de l'entrepôt à un instant de la simulation : quais, stock, préparateurs et files d'attente.
 * Un curseur parcourt la journée relevée toutes les 15 minutes.
 */
export function WarehouseReplay({ timeline, parameters }: Props) {
  const [index, setIndex] = useState(0);
  const [playing, setPlaying] = useState(false);
  const last = timeline.length - 1;

  useEffect(() => {
    if (!playing) return;
    const timer = window.setInterval(() => {
      setIndex((i) => {
        if (i >= last) {
          setPlaying(false);
          return i;
        }
        return i + 1;
      });
    }, 180);
    return () => window.clearInterval(timer);
  }, [playing, last]);

  if (timeline.length === 0) return <p className="empty">Aucun relevé pour cette exécution.</p>;
  const point = timeline[Math.min(index, last)];
  const stockRatio = point.stock / parameters.storageCapacity;

  function togglePlay() {
    if (!playing && index >= last) setIndex(0);
    setPlaying((p) => !p);
  }

  return (
    <section className="replay panel" aria-labelledby="replay-title">
      <div className="page-head">
        <div>
          <h2 id="replay-title">Rejouer la journée</h2>
          <p>Le plan de l'entrepôt, relevé toutes les 15 minutes.</p>
        </div>
        <output className="replay-clock" aria-live="off" htmlFor="replay-cursor">
          {formatSimTime(point.minute)}
        </output>
      </div>

      <div className="replay-controls">
        <button type="button" className="button" onClick={togglePlay}>
          {playing ? 'Mettre en pause' : index >= last ? 'Rejouer depuis le début' : 'Lancer la lecture'}
        </button>
        <label htmlFor="replay-cursor" className="meta">
          Instant
        </label>
        <input
          id="replay-cursor"
          type="range"
          min={0}
          max={last}
          value={index}
          onChange={(e) => {
            setPlaying(false);
            setIndex(Number(e.target.value));
          }}
          aria-valuetext={formatSimTime(point.minute)}
        />
      </div>

      <div className="floor">
        <div className="zone" aria-label="Zone de réception">
          <span className="zone-title">Réception</span>
          <span className="zone-figure">
            {point.busyDocks} quai(s) occupé(s) sur {parameters.docks}
          </span>
          <div className="slots">
            {Array.from({ length: parameters.docks }, (_, i) => (
              <span key={i} className={`slot${i < point.busyDocks ? ' busy' : ''}`} aria-hidden="true">
                Q{i + 1}
              </span>
            ))}
          </div>
          <span className="zone-figure">{point.trucksWaiting} camion(s) en attente d'un quai</span>
          <Queue count={point.trucksWaiting} />
        </div>

        <div className="zone" aria-label="Zone de stockage">
          <span className="zone-title">Stockage</span>
          <span className="zone-figure">
            {point.stock} palettes sur {parameters.storageCapacity} ({Math.round(stockRatio * 100)} %)
          </span>
          <div
            className="gauge"
            role="meter"
            aria-label="Remplissage du stock"
            aria-valuemin={0}
            aria-valuemax={parameters.storageCapacity}
            aria-valuenow={point.stock}
          >
            <div className="gauge-fill" style={{ width: `${Math.min(100, stockRatio * 100)}%` }} />
          </div>
        </div>

        <div className="zone" aria-label="Zone d'expédition">
          <span className="zone-title">Expédition</span>
          <span className="zone-figure">
            {point.busyPickers} préparateur(s) occupé(s) sur {parameters.pickers}
          </span>
          <div className="slots">
            {Array.from({ length: parameters.pickers }, (_, i) => (
              <span key={i} className={`slot${i < point.busyPickers ? ' busy' : ''}`} aria-hidden="true">
                P{i + 1}
              </span>
            ))}
          </div>
          <span className="zone-figure">{point.ordersBacklog} commande(s) en attente</span>
          <Queue count={point.ordersBacklog} orders />
        </div>
      </div>
    </section>
  );
}

function Queue({ count, orders = false }: { count: number; orders?: boolean }) {
  const shown = Math.min(count, MAX_TOKENS);
  return (
    <div className={`queue${orders ? ' orders' : ''}`} aria-hidden="true">
      {Array.from({ length: shown }, (_, i) => (
        <span key={i} />
      ))}
      {count > MAX_TOKENS && <em className="meta">+{count - MAX_TOKENS}</em>}
    </div>
  );
}
