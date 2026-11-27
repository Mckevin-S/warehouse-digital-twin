import { kpis } from '../test/fixtures';
import { kpiItems } from './kpiItems';

describe('kpiItems', () => {
  it('met en alerte un taux de service sous 90 % et des palettes refusées', () => {
    const items = kpiItems({ ...kpis, serviceLevel: 0.85, palletsRefused: 12 });
    expect(items.find((i) => i.label.startsWith('Taux de service'))?.alerting).toBe(true);
    expect(items.find((i) => i.label.startsWith('Palettes refusées'))?.alerting).toBe(true);
  });

  it("n'alerte pas sur une journée saine", () => {
    expect(kpiItems(kpis).filter((i) => i.alerting)).toEqual([]);
  });
});
