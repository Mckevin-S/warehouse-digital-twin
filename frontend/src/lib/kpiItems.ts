import type { Kpis } from '../api/types';
import { formatInteger, formatMinutes, formatNumber, formatRate } from './format';

export interface Item {
  label: string;
  value: string;
  detail?: string;
  alerting?: boolean;
}

export function kpiItems(k: Kpis): Item[] {
  return [
    {
      label: 'Taux de service (expédiées en 4 h ou moins)',
      value: formatRate(k.serviceLevel),
      alerting: k.serviceLevel < 0.9,
    },
    {
      label: 'Commandes expédiées',
      value: `${formatInteger(k.ordersShipped)} / ${formatInteger(k.ordersReceived)}`,
      detail: `${formatInteger(k.ordersBacklogAtEnd)} en attente à la fin`,
    },
    {
      label: 'Délai moyen de commande',
      value: formatMinutes(k.averageOrderLeadTimeMinutes),
      detail: `95e centile : ${formatMinutes(k.p95OrderLeadTimeMinutes)}`,
    },
    {
      label: 'Attente moyenne des camions',
      value: formatMinutes(k.averageTruckWaitMinutes),
      detail: `95e centile : ${formatMinutes(k.p95TruckWaitMinutes)}, max : ${formatMinutes(k.maxTruckWaitMinutes)}`,
      alerting: k.p95TruckWaitMinutes > 60,
    },
    {
      label: 'Camions déchargés',
      value: `${formatInteger(k.trucksUnloaded)} / ${formatInteger(k.trucksArrived)}`,
      detail: `${formatInteger(k.trucksWaitingAtEnd)} encore à quai ou en attente`,
    },
    { label: 'Occupation des quais', value: formatRate(k.dockUtilization) },
    { label: 'Occupation des préparateurs', value: formatRate(k.pickerUtilization) },
    {
      label: 'Stock moyen',
      value: `${formatNumber(k.averageStock)} pal.`,
      detail: `max : ${formatInteger(k.maxStock)}, à la fin : ${formatInteger(k.finalStock)}`,
    },
    {
      label: 'Palettes refusées (entrepôt plein)',
      value: formatInteger(k.palletsRefused),
      detail: `${formatInteger(k.palletsReceived)} palettes reçues`,
      alerting: k.palletsRefused > 0,
    },
  ];
}

