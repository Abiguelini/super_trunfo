import type { GameStateResponse } from '../api/types';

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
      className="rounded-2xl border border-stone-200 bg-white p-4 shadow-sm"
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

        <div className="flex flex-wrap items-center gap-2">
          <span className="rounded-full bg-stone-100 px-3 py-1 text-xs font-semibold text-stone-800">
            Rodada {currentRoundDisplay} de {gameState.maxRounds}
          </span>
          {gameState.status === 'IN_PROGRESS' && (
            <span
              className={`rounded-full px-3 py-1 text-xs font-bold ${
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
        <div className="rounded-xl bg-emerald-50 px-3 py-2.5">
          <dt className="text-xs font-medium text-emerald-900">Minhas cartas</dt>
          <dd className="mt-0.5 text-2xl font-extrabold text-emerald-950">
            {gameState.playerCardCount}
          </dd>
        </div>

        <div className="rounded-xl bg-amber-50 px-3 py-2.5">
          <dt className="text-xs font-medium text-amber-900">Monte de empate</dt>
          <dd className="mt-0.5 text-2xl font-extrabold text-amber-950">
            {gameState.tiePileSize}
          </dd>
        </div>

        <div className="rounded-xl bg-stone-100 px-3 py-2.5">
          <dt className="text-xs font-medium text-stone-700">Computador</dt>
          <dd className="mt-0.5 text-2xl font-extrabold text-stone-900">
            {gameState.cpuCardCount}
          </dd>
        </div>
      </dl>
    </section>
  );
}
