import type { GameStateResponse } from '../api/types';
import { CardBack } from './CardBack';
import { CardView } from './CardView';
import { ScoreBoard } from './ScoreBoard';

interface GameTableProps {
  gameState: GameStateResponse;
  isSubmitting: boolean;
  onChooseAttribute: (attributeId: number) => void;
  onPlayCpuTurn: () => void;
}

/**
 * Mesa principal da partida em andamento:
 * - Exibe placar, rodada atual e de quem é a vez.
 * - Na vez do jogador, os 5 atributos da carta do topo ficam clicáveis.
 * - Na vez do computador, exibe o botão "Ver jogada do computador".
 */
export function GameTable({
  gameState,
  isSubmitting,
  onChooseAttribute,
  onPlayCpuTurn,
}: GameTableProps) {
  const isPlayerTurn = gameState.currentTurn === 'PLAYER';
  const topCard = gameState.playerTopCard;

  return (
    <div className="space-y-5">
      <ScoreBoard gameState={gameState} />

      {/* Faixa de instrução do turno */}
      <div
        aria-live="polite"
        className={`flex flex-col gap-3 rounded-2xl border px-4 py-3.5 sm:flex-row sm:items-center sm:justify-between ${
          isPlayerTurn
            ? 'border-emerald-300 bg-emerald-50 text-emerald-950'
            : 'border-amber-300 bg-amber-50 text-amber-950'
        }`}
      >
        <div>
          <p className="text-sm font-bold">
            {isPlayerTurn
              ? 'É a sua vez! Escolha um atributo da sua carta abaixo.'
              : 'É a vez do computador escolher o atributo da rodada.'}
          </p>
          {topCard?.superTrump && (
            <p className="mt-1 text-xs font-medium text-amber-900">
              Você está com o Super Trunfo! Ele vence qualquer carta, exceto as do Grupo{' '}
              {gameState.superTrumpDefeatedByGroup}.
            </p>
          )}
        </div>

        {!isPlayerTurn && (
          <button
            type="button"
            disabled={isSubmitting}
            onClick={onPlayCpuTurn}
            className="shrink-0 cursor-pointer rounded-xl bg-amber-800 px-4 py-2.5 text-sm font-bold text-white shadow-sm transition hover:bg-amber-900 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-amber-900 disabled:cursor-not-allowed disabled:opacity-60"
          >
            {isSubmitting ? 'Processando jogada...' : 'Ver jogada do computador'}
          </button>
        )}
      </div>

      {/* Mesa com carta do jogador + carta oculta do computador */}
      <div className="grid grid-cols-1 gap-6 md:grid-cols-2 md:items-start">
        <div>
          {topCard ? (
            <CardView
              key={topCard.code}
              card={topCard}
              ownerLabel="Sua carta"
              interactive={isPlayerTurn}
              disabled={isSubmitting}
              onSelectAttribute={onChooseAttribute}
            />
          ) : (
            <div className="rounded-2xl border border-stone-200 bg-white p-6 text-center text-sm text-stone-600">
              Você não possui cartas na mão neste momento.
            </div>
          )}
        </div>

        <div className="space-y-3">
          <CardBack cardCount={gameState.cpuCardCount} />
          {isSubmitting && (
            <p
              role="status"
              className="text-center text-sm font-medium text-emerald-900"
            >
              Enviando jogada para o servidor...
            </p>
          )}
        </div>
      </div>
    </div>
  );
}
