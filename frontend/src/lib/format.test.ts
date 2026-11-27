import { formatDelta, formatMinutes, formatRate, formatSimTime, perHour } from './format';

const nbsp = (s: string) => s.replace(/[\u202f\u00a0]/g, ' ');

describe('formatMinutes', () => {
  it('affiche les minutes sous une heure', () => {
    expect(nbsp(formatMinutes(12.4))).toBe('12,4 min');
    expect(nbsp(formatMinutes(0))).toBe('0 min');
  });
  it('affiche heures et minutes au-delà', () => {
    expect(formatMinutes(125)).toBe('2 h 05');
    expect(formatMinutes(60)).toBe('1 h 00');
    expect(formatMinutes(119.8)).toBe('2 h 00');
  });
});

describe('formatSimTime', () => {
  it("donne le jour et l'heure de la simulation", () => {
    expect(formatSimTime(0)).toBe('J1 00:00');
    expect(formatSimTime(405)).toBe('J1 06:45');
    expect(formatSimTime(1440 + 75)).toBe('J2 01:15');
  });
});

describe('formatDelta', () => {
  it('signe les écarts et exprime les pourcentages en points', () => {
    expect(nbsp(formatDelta(-7.5, 'min'))).toBe('−7,5 min');
    expect(formatDelta(10, '%')).toBe('+10 pt');
    expect(formatDelta(0, 'palettes')).toBe('0');
  });
});

describe('formatRate et perHour', () => {
  it('convertissent taux et temps entre arrivées', () => {
    expect(nbsp(formatRate(0.983))).toBe('98,3 %');
    expect(perHour(40)).toBe('1,5');
    expect(perHour(12)).toBe('5');
  });
});
