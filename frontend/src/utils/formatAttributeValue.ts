/**
 * Formata valores numéricos dos atributos em pt-BR com conversão inteligente de unidade.
 * Exemplos:
 * - 0.008 kg -> "8 g"
 * - 125000 kg -> "125 t"
 * - 135 cm -> "1,35 m"
 * - threat_level 3 -> "3 — Criticamente em Perigo (CR)"
 */

const THREAT_LEVEL_LABELS: Record<number, string> = {
  1: '1 — Vulnerável (VU)',
  2: '2 — Em Perigo (EN)',
  3: '3 — Criticamente em Perigo (CR)',
  4: '4 — Extinta na Natureza (EW)',
};

const THREAT_LEVEL_SHORT: Record<number, string> = {
  1: '1 (VU)',
  2: '2 (EN)',
  3: '3 (CR)',
  4: '4 (EW)',
};

export function formatPtBrNumber(value: number, maxFractionDigits = 2): string {
  return new Intl.NumberFormat('pt-BR', {
    minimumFractionDigits: 0,
    maximumFractionDigits: maxFractionDigits,
  }).format(value);
}

export interface FormatAttributeOptions {
  /** Versão compacta usada em tabelas de histórico/comparação resumida. */
  compact?: boolean;
}

export function formatAttributeValue(
  value: number,
  code: string,
  unit: string,
  options: FormatAttributeOptions = {},
): string {
  if (!Number.isFinite(value)) {
    return '—';
  }

  const normalizedCode = code.trim().toLowerCase();
  const normalizedUnit = unit.trim().toLowerCase();

  // Peso (kg -> g abaixo de 1 kg; t a partir de 1.000 kg)
  if (normalizedCode === 'average_weight_kg' || normalizedUnit === 'kg') {
    if (value > 0 && value < 1) {
      const grams = value * 1000;
      return `${formatPtBrNumber(grams, 2)} g`;
    }
    if (value >= 1000) {
      const tons = value / 1000;
      return `${formatPtBrNumber(tons, 2)} t`;
    }
    return `${formatPtBrNumber(value, 2)} kg`;
  }

  // Comprimento (cm -> m a partir de 100 cm)
  if (normalizedCode === 'average_length_cm' || normalizedUnit === 'cm') {
    if (value >= 100) {
      const meters = value / 100;
      return `${formatPtBrNumber(meters, 2)} m`;
    }
    return `${formatPtBrNumber(value, 2)} cm`;
  }

  // Nível de ameaça (escala 1-4 da Portaria MMA 148/2022)
  if (normalizedCode === 'threat_level') {
    const level = Math.round(value);
    const map = options.compact ? THREAT_LEVEL_SHORT : THREAT_LEVEL_LABELS;
    return map[level] ?? `${formatPtBrNumber(value, 0)} / 4`;
  }

  // Longevidade documentada
  if (normalizedCode === 'lifespan_years' || normalizedUnit === 'anos') {
    const formatted = formatPtBrNumber(value, 1);
    return value === 1 ? `${formatted} ano` : `${formatted} anos`;
  }

  // Filhotes por ninhada/postura
  if (normalizedCode === 'offspring_per_litter') {
    const formatted = formatPtBrNumber(value, 1);
    if (options.compact) {
      return formatted;
    }
    return value === 1 ? `${formatted} filhote/ovo` : `${formatted} filhotes/ovos`;
  }

  const formatted = formatPtBrNumber(value, 2);
  return unit ? `${formatted} ${unit}` : formatted;
}
