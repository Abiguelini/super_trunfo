import type { CpuDifficulty, FinishReason, RoundResult, TurnOwner } from '../api/types';

export interface GroupVisualTheme {
  code: string;
  label: string;
  shortLabel: string;
  headerBg: string;
  badgeBg: string;
  badgeText: string;
  borderColor: string;
  fallbackBg: string;
  fallbackText: string;
  accentRing: string;
}

const DEFAULT_GROUP_THEME: GroupVisualTheme = {
  code: '?',
  label: 'Fauna Brasileira',
  shortLabel: 'Fauna',
  headerBg: 'bg-emerald-800',
  badgeBg: 'bg-emerald-100',
  badgeText: 'text-emerald-900',
  borderColor: 'border-emerald-700',
  fallbackBg: 'from-emerald-100 via-stone-100 to-emerald-50',
  fallbackText: 'text-emerald-900',
  accentRing: 'focus-visible:ring-emerald-600',
};

/**
 * Paleta ecológica própria por grupo do baralho Animais Ameaçados do Brasil:
 * - A: Mamíferos Terrestres (verde-floresta)
 * - B: Fauna Aquática e Marinha (azul-petróleo / rio)
 * - C: Répteis e Peixes (ocre / terracota)
 * - D: Aves (âmbar-dourado / cerrado)
 */
export const GROUP_THEMES: Record<string, GroupVisualTheme> = {
  A: {
    code: 'A',
    label: 'Mamíferos Terrestres',
    shortLabel: 'Grupo A',
    headerBg: 'bg-emerald-900',
    badgeBg: 'bg-emerald-100',
    badgeText: 'text-emerald-950',
    borderColor: 'border-emerald-800',
    fallbackBg: 'from-emerald-100 via-lime-50 to-stone-100',
    fallbackText: 'text-emerald-950',
    accentRing: 'focus-visible:ring-emerald-700',
  },
  B: {
    code: 'B',
    label: 'Fauna Aquática e Marinha',
    shortLabel: 'Grupo B',
    headerBg: 'bg-teal-900',
    badgeBg: 'bg-teal-100',
    badgeText: 'text-teal-950',
    borderColor: 'border-teal-800',
    fallbackBg: 'from-teal-100 via-cyan-50 to-stone-100',
    fallbackText: 'text-teal-950',
    accentRing: 'focus-visible:ring-teal-700',
  },
  C: {
    code: 'C',
    label: 'Répteis e Peixes',
    shortLabel: 'Grupo C',
    headerBg: 'bg-amber-900',
    badgeBg: 'bg-amber-100',
    badgeText: 'text-amber-950',
    borderColor: 'border-amber-800',
    fallbackBg: 'from-amber-100 via-orange-50 to-stone-100',
    fallbackText: 'text-amber-950',
    accentRing: 'focus-visible:ring-amber-700',
  },
  D: {
    code: 'D',
    label: 'Aves',
    shortLabel: 'Grupo D',
    headerBg: 'bg-lime-900',
    badgeBg: 'bg-lime-100',
    badgeText: 'text-lime-950',
    borderColor: 'border-lime-800',
    fallbackBg: 'from-lime-100 via-yellow-50 to-stone-100',
    fallbackText: 'text-lime-950',
    accentRing: 'focus-visible:ring-lime-700',
  },
};

export function getGroupTheme(group: string): GroupVisualTheme {
  return GROUP_THEMES[group.toUpperCase()] ?? DEFAULT_GROUP_THEME;
}

export function describeFinishReason(
  reason: FinishReason | null,
  winner: TurnOwner | null,
): string {
  switch (reason) {
    case 'CARDS_DEPLETED':
      if (winner === 'PLAYER') {
        return 'O computador ficou sem cartas na mão.';
      }
      if (winner === 'CPU') {
        return 'Você ficou sem cartas na mão.';
      }
      return 'As cartas de um dos jogadores acabaram.';
    case 'TIE_ON_LAST_CARD':
      if (winner === 'PLAYER') {
        return 'Empate na última carta: o computador ficou sem cartas para desempatar.';
      }
      if (winner === 'CPU') {
        return 'Empate na última carta: você ficou sem cartas para desempatar.';
      }
      return 'Empate na última carta: ambos ficaram sem cartas para desempatar.';
    case 'MAX_ROUNDS_REACHED':
      if (winner === null) {
        return 'Limite máximo de rodadas atingido com a mesma quantidade de cartas na mão.';
      }
      return 'Limite máximo de rodadas atingido — venceu quem terminou com mais cartas na mão.';
    default:
      return 'Partida encerrada.';
  }
}

export function describeRoundResult(result: RoundResult): string {
  switch (result) {
    case 'PLAYER_WIN':
      return 'Você venceu a rodada!';
    case 'CPU_WIN':
      return 'O computador venceu a rodada.';
    case 'DRAW':
      return 'Empate na rodada!';
  }
}

export function describeDifficulty(difficulty: CpuDifficulty): string {
  return difficulty === 'EASY' ? 'Fácil' : 'Normal';
}
