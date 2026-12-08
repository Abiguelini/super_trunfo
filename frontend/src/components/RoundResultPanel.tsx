import { useEffect, useState } from 'react';
import type { RoundResponse } from '../api/types';
import { formatAttributeValue } from '../utils/formatAttributeValue';
import { describeRoundResult } from '../utils/groupTheme';
import { CardBack } from './CardBack';
import { CardView } from './CardView';
import { ScoreBoard } from './ScoreBoard';
import { SourceLinks } from './SourceLinks';

interface RoundResultPanelProps {
  round: RoundResponse;
  onContinue: () => void;
}

/**
 * Tela de resultado da rodada resolvida:
 * - Revela a carta do computador com animação simples de virar (respeitando prefers-reduced-motion).
 * - Destaca o atributo escolhido, os valores comparados e se o Super Trunfo decidiu.
 * - Mostra o "Você sabia?" da carta vencedora com fontes clicáveis; em empate, mostra o monte acumulado.
 */
export function RoundResultPanel({ round, onContinue }: RoundResultPanelProps) {
  const [isCpuCardRevealed, setIsCpuCardRevealed] = useState(false);

  useEffect(() => {
    setIsCpuCardRevealed(false);

    const prefersReducedMotion =
      typeof window !== 'undefined' &&
      typeof window.matchMedia === 'function' &&
      window.matchMedia('(prefers-reduced-motion: reduce)').matches;

    if (prefersReducedMotion) {
      setIsCpuCardRevealed(true);
      return;
    }

    const frameId = window.requestAnimationFrame(() => {
      setIsCpuCardRevealed(true);
    });

    return () => window.cancelAnimationFrame(frameId);
  }, [round.roundNumber]);

  const attr = round.chosenAttribute;
  const formattedPlayerValue = formatAttributeValue(round.playerValue, attr.code, attr.unit);
  const formattedCpuValue = formatAttributeValue(round.cpuValue, attr.code, attr.unit);
  const isDraw = round.result === 'DRAW';
  const isGameFinished = round.gameState.status === 'FINISHED';

  const resultBannerStyles =
    round.result === 'PLAYER_WIN'
      ? 'border-emerald-400 bg-emerald-50 text-emerald-950'
      : round.result === 'CPU_WIN'
        ? 'border-rose-300 bg-rose-50 text-rose-950'
        : 'border-amber-400 bg-amber-50 text-amber-950';

  const winnerCardName =
    round.result === 'PLAYER_WIN'
      ? round.playerCard.name
      : round.result === 'CPU_WIN'
        ? round.cpuCard.name
        : null;

  return (
    <div className="space-y-5">
      <ScoreBoard gameState={round.gameState} />

      {/* Resumo principal da rodada */}
      <section
        aria-live="polite"
        aria-label={`Resultado da rodada ${round.roundNumber}`}
        className={`animate-fade-in rounded-2xl border-2 p-4 shadow-sm sm:p-5 ${resultBannerStyles}`}
      >
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div>
            <p className="text-xs font-bold tracking-wider uppercase opacity-80">
              Rodada {round.roundNumber} • Escolhida por{' '}
              {round.turnOwner === 'PLAYER' ? 'você' : 'computador'}
            </p>
            <h2 className="mt-1 text-xl font-extrabold sm:text-2xl">
              {describeRoundResult(round.result)}
            </h2>
          </div>

          {round.decidedBySuperTrump && (
            <span className="rounded-full bg-amber-300 px-3 py-1 text-xs font-extrabold tracking-wide text-amber-950 uppercase">
              Decidido pelo Super Trunfo
            </span>
          )}
        </div>

        {/* Comparação destacada do atributo */}
        <div className="mt-4 rounded-xl border border-black/10 bg-white/80 p-3 text-stone-900">
          <div className="flex flex-wrap items-center gap-2 text-xs font-semibold text-stone-600">
            <span>Atributo disputado:</span>
            <span className="font-bold text-stone-950">{attr.name}</span>
            {!attr.higherWins && (
              <span className="rounded-full bg-amber-200 px-2 py-0.5 text-[11px] font-bold text-amber-950">
                menor vence
              </span>
            )}
          </div>

          <div className="mt-2 grid grid-cols-2 gap-3 text-center">
            <div className="rounded-lg bg-stone-50 px-3 py-2">
              <p className="text-xs text-stone-600">Você ({round.playerCard.code})</p>
              <p className="mt-0.5 text-base font-extrabold text-emerald-950 sm:text-lg">
                {formattedPlayerValue}
              </p>
            </div>
            <div className="rounded-lg bg-stone-50 px-3 py-2">
              <p className="text-xs text-stone-600">Computador ({round.cpuCard.code})</p>
              <p className="mt-0.5 text-base font-extrabold text-stone-900 sm:text-lg">
                {formattedCpuValue}
              </p>
            </div>
          </div>
        </div>

        {/* Você sabia? (quando houve vencedor) ou aviso de empate + monte acumulado */}
        {isDraw ? (
          <div className="mt-4 rounded-xl border border-amber-300 bg-white/85 p-4 text-sm text-amber-950">
            <p className="font-bold">Empate! Nenhuma carta venceu esta rodada.</p>
            <p className="mt-1">
              As duas cartas foram para o monte de empate. Agora há{' '}
              <strong>
                {round.tiePileSizeAfter}{' '}
                {round.tiePileSizeAfter === 1 ? 'carta acumulada' : 'cartas acumuladas'}
              </strong>{' '}
              esperando o próximo vencedor.
            </p>
          </div>
        ) : (
          round.winnerFunFact && (
            <div className="mt-4 rounded-xl border border-emerald-200 bg-white/90 p-4 text-stone-900">
              <p className="text-xs font-extrabold tracking-wider text-emerald-800 uppercase">
                Você sabia?{winnerCardName ? ` — ${winnerCardName}` : ''}
              </p>
              <p className="mt-1.5 text-sm leading-relaxed text-stone-800">
                {round.winnerFunFact}
              </p>
              {round.winnerFunFactSource && (
                <p className="mt-2 text-xs text-stone-600">
                  Fonte: <SourceLinks source={round.winnerFunFactSource} />
                </p>
              )}
            </div>
          )
        )}

        <div className="mt-5 flex justify-end">
          <button
            type="button"
            onClick={onContinue}
            className="w-full cursor-pointer rounded-xl bg-emerald-800 px-5 py-3 text-sm font-bold text-white shadow-sm transition hover:bg-emerald-900 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-emerald-900 sm:w-auto"
          >
            {isGameFinished ? 'Ver resultado final' : 'Próxima rodada'}
          </button>
        </div>
      </section>

      {/* Cartas comparadas lado a lado com flip na carta do computador */}
      <div className="grid grid-cols-1 gap-6 md:grid-cols-2 md:items-start">
        <CardView
          key={round.playerCard.code}
          card={round.playerCard}
          ownerLabel="Sua carta"
          highlightedAttributeId={attr.id}
        />

        <div className="card-flip-scene">
          <div className={`card-flip-inner ${isCpuCardRevealed ? 'is-flipped' : ''}`}>
            <div
              className="card-flip-face absolute inset-0"
              aria-hidden={isCpuCardRevealed}
            >
              <CardBack label="Verso da carta do computador" />
            </div>
            <div className="card-flip-face card-flip-front">
              <CardView
                key={round.cpuCard.code}
                card={round.cpuCard}
                ownerLabel="Carta do computador"
                highlightedAttributeId={attr.id}
              />
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
