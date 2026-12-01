import { describe, expect, it } from 'vitest';
import { formatAttributeValue } from '../utils/formatAttributeValue';

describe('formatAttributeValue', () => {
  it('converte pesos menores que 1 kg para gramas em pt-BR', () => {
    expect(formatAttributeValue(0.008, 'average_weight_kg', 'kg')).toBe('8 g');
    expect(formatAttributeValue(0.6, 'average_weight_kg', 'kg')).toBe('600 g');
    expect(formatAttributeValue(0.0085, 'average_weight_kg', 'kg')).toBe('8,5 g');
  });

  it('converte pesos iguais ou maiores que 1000 kg para toneladas em pt-BR', () => {
    expect(formatAttributeValue(125000, 'average_weight_kg', 'kg')).toBe('125 t');
    expect(formatAttributeValue(1500, 'average_weight_kg', 'kg')).toBe('1,5 t');
    expect(formatAttributeValue(25, 'average_weight_kg', 'kg')).toBe('25 kg');
  });

  it('converte comprimentos a partir de 100 cm para metros em pt-BR', () => {
    expect(formatAttributeValue(58, 'average_length_cm', 'cm')).toBe('58 cm');
    expect(formatAttributeValue(135, 'average_length_cm', 'cm')).toBe('1,35 m');
    expect(formatAttributeValue(2500, 'average_length_cm', 'cm')).toBe('25 m');
  });

  it('formata nível de ameaça, longevidade e filhotes por ninhada', () => {
    expect(formatAttributeValue(3, 'threat_level', 'escala 1-4')).toBe(
      '3 — Criticamente em Perigo (CR)',
    );
    expect(formatAttributeValue(3, 'threat_level', 'escala 1-4', { compact: true })).toBe(
      '3 (CR)',
    );
    expect(formatAttributeValue(50, 'lifespan_years', 'anos')).toBe('50 anos');
    expect(formatAttributeValue(1, 'offspring_per_litter', 'filhotes/ovos')).toBe(
      '1 filhote/ovo',
    );
    expect(formatAttributeValue(2.5, 'offspring_per_litter', 'filhotes/ovos')).toBe(
      '2,5 filhotes/ovos',
    );
  });
});
