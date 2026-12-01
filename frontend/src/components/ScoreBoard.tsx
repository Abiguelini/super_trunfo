import type { GameStateResponse } from '../api/types';
import { describeDifficulty } from '../utils/groupTheme';

interface ScoreBoardProps {
  gameState: GameStateResponse;
}

export function ScoreBoard({ gameState }: ScoreBoardProps) {
  const isPlayerTurn = gameState.currentTurn === 'PLAYER';
  const currentRoundDisplay =
    gameState.status === 'IN_PROGRESS'
      ? Math.min(gameState.roundCount + 1, gameState.maxRounds)
      : gameState.roundCount;

  return (
    <section
      aria-label="Placar da partida"
      className="rounded-2xl border border-stone-200 bg-white p-3.5 shadow-sm sm:p-4"
    >
      <div className="flex flex-wrap items-center justify-between gap-2 border-b border-stone-100 pb-3">
        <div>
          <p className="text-xs font-semibold tracking-wide text-emerald-800 uppercase">
            {gameState.deckName}
          </p>
          <p className="text-sm font-medium text-stone-700">
            Jogador: <strong className="text-stone-950">{gameState.playerNickname}</strong>
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-1.5 sm:gap-2">
          <span className="rounded-full bg-stone-100 px-2.5 py-1 text-xs font-semibold text-stone-800 sm:px-3">
            CPU: {describeDifficulty(gameState.difficulty)}
          </span>
          <span className="rounded-full bg-stone-100 px-2.5 py-1 text-xs font-semibold text-stone-800 sm:px-3">
            Rodada {currentRoundDisplay} de {gameState.maxRounds}
          </span>
          {gameState.status === 'IN_PROGRESS' && (
            <span
              className={`rounded-full px-2.5 py-1 text-xs font-bold sm:px-3 ${
                isPlayerTurn
                  ? 'bg-emerald-100 text-emerald-950'
                  : 'bg-amber-100 text-amber-950'
              }`}
            >
              {isPlayerTurn ? 'Sua vez' : 'Vez do computador'}
            </span>
          )}
        </div>
      </div>

      <dl className="mt-3 grid grid-cols-3 gap-2 text-center sm:gap-4">
        <div className="rounded-xl bg-emerald-50 px-2 py-2 sm:px-3 sm:py-2.5">
          <dt className="text-[11px] font-medium text-emerald-900 sm:text-xs">Minhas cartas</dt>
          <dd className="mt-0.5 text-xl font-extrabold text-emerald-950 sm:text-2xl">
            {gameState.playerCardCount}
          </dd>
        </div>

        <div className="rounded-xl bg-amber-50 px-2 py-2 sm:px-3 sm:py-2.5">
          <dt className="text-[11px] font-medium text-amber-900 sm:text-xs">Empate</dt>
          <dd className="mt-0.5 text-xl font-extrabold text-amber-950 sm:text-2xl">
            {gameState.tiePileSize}
          </dd>
        </div>

        <div className="rounded-xl bg-stone-100 px-2 py-2 sm:px-3 sm:py-2.5">
          <dt className="text-[11px] font-medium text-stone-700 sm:text-xs">Computador</dt>
          <dd className="mt-0.5 text-xl font-extrabold text-stone-900 sm:text-2xl">
            {gameState.cpuCardCount}
          </dd>
        </div>
      </dl>
    </section>
  );
}
