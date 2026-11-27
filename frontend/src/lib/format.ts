const number = new Intl.NumberFormat('fr-FR', { maximumFractionDigits: 1 });
const integer = new Intl.NumberFormat('fr-FR', { maximumFractionDigits: 0 });
const dateTime = new Intl.DateTimeFormat('fr-FR', { dateStyle: 'medium', timeStyle: 'short', timeZone: 'Europe/Paris' });

/** Durée en minutes, lisible : « 45 min », « 2 h 05 ». */
export function formatMinutes(minutes: number): string {
  if (minutes < 60) return `${number.format(minutes)} min`;
  const h = Math.floor(minutes / 60);
  const m = Math.round(minutes - h * 60);
  return m === 60 ? `${h + 1} h 00` : `${h} h ${String(m).padStart(2, '0')}`;
}

/** Taux entre 0 et 1, affiché en pourcentage. */
export function formatRate(rate: number): string {
  return `${number.format(rate * 100)} %`;
}

export function formatNumber(value: number): string {
  return number.format(value);
}

export function formatInteger(value: number): string {
  return integer.format(value);
}

export function formatDateTime(iso: string): string {
  return dateTime.format(new Date(iso));
}

/** Heure de la journée simulée à partir de la minute écoulée : « J1 06:45 ». */
export function formatSimTime(minute: number): string {
  const day = Math.floor(minute / 1440) + 1;
  const inDay = minute % 1440;
  const h = String(Math.floor(inDay / 60)).padStart(2, '0');
  const m = String(inDay % 60).padStart(2, '0');
  return `J${day} ${h}:${m}`;
}

/** Valeur d'un écart de comparaison, avec son signe et son unité. */
export function formatDelta(delta: number, unit: string): string {
  const sign = delta > 0 ? '+' : delta < 0 ? '−' : '';
  const value = number.format(Math.abs(delta));
  const suffix = unit === '%' ? ' pt' : unit === 'min' ? ' min' : '';
  return `${sign}${value}${suffix}`;
}

/** Arrivées par heure à partir d'un temps moyen entre arrivées. */
export function perHour(interarrivalMinutes: number): string {
  return number.format(60 / interarrivalMinutes);
}
