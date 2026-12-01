import { Link } from 'react-router-dom';
import type { GameHistoryResponse, GameStateResponse } from '../api/types';
import { formatAttributeValue } from '../utils/formatAttributeValue';
import { describeDifficulty, describeFinishReason } from '../utils/groupTheme';
import { ErrorBanner } from './ErrorBanner';

interface GameFinishedProps {
  gameState: GameStateResponse;
  history: GameHistoryResponse | null;
  historyLoading: boolean;
  historyError: string | null;
  isCreatingNewGame: boolean;
  onPlayAgain: () => void;
}

/**
 * Tela de fim de partida:
 * - Mostra vencedor (PLAYER, CPU ou empate final), motivo em texto claro e placar final.
 * - Exibe estatísticas e histórico de rodadas vindos de GET /api/games/{id}/history.
 */
export function GameFinished({
  gameState,
  history,
  historyLoading,
  historyError,
  isCreatingNewGame,
  onPlayAgain,
}: GameFinishedProps) {
  const headline =
    gameState.winner === 'PLAYER'
      ? 'Parabéns! Você venceu a partida!'
      : gameState.winner === 'CPU'
        ? 'O computador venceu a partida'
        : 'Empate final!';

  const bannerStyles =
    gameState.winner === 'PLAYER'
      ? 'border-emerald-400 bg-emerald-50 text-emerald-950'
      : gameState.winner === 'CPU'
        ? 'border-stone-300 bg-stone-100 text-stone-950'
        : 'border-amber-400 bg-amber-50 text-amber-950';

  const reasonText = describeFinishReason(gameState.finishReason, gameState.winner);

  return (
    <div className="space-y-6">
      <section
        aria-label="Resumo final da partida"
        className={`animate-fade-in rounded-2xl border-2 p-4 shadow-sm sm:p-6 ${bannerStyles}`}
      >
        <p className="text-xs font-bold tracking-wider uppercase opacity-80">
          Partida #{gameState.gameId} • CPU {describeDifficulty(gameState.difficulty)} •{' '}
          {gameState.deckName}
        </p>
        <h1 className="mt-1 text-2xl font-extrabold sm:text-3xl">{headline}</h1>
        <p className="mt-2 text-sm font-medium sm:text-base">{reasonText}</p>

        <dl className="mt-5 grid grid-cols-3 gap-3 text-center">
          <div className="rounded-xl bg-white/85 px-3 py-3 text-stone-900">
            <dt className="text-xs font-medium text-stone-600">Suas cartas</dt>
            <dd className="mt-0.5 text-2xl font-extrabold text-emerald-950">
              {gameState.playerCardCount}
            </dd>
          </div>
          <div className="rounded-xl bg-white/85 px-3 py-3 text-stone-900">
            <dt className="text-xs font-medium text-stone-600">Computador</dt>
            <dd className="mt-0.5 text-2xl font-extrabold text-stone-900">
              {gameState.cpuCardCount}
            </dd>
          </div>
          <div className="rounded-xl bg-white/85 px-3 py-3 text-stone-900">
            <dt className="text-xs font-medium text-stone-600">Monte final</dt>
            <dd className="mt-0.5 text-2xl font-extrabold text-amber-900">
              {gameState.tiePileSize}
            </dd>
          </div>
        </dl>

        <div className="mt-6 flex flex-wrap gap-3">
          <button
            type="button"
            disabled={isCreatingNewGame}
            onClick={onPlayAgain}
            className="cursor-pointer rounded-xl bg-emerald-800 px-5 py-3 text-sm font-bold text-white shadow-sm transition hover:bg-emerald-900 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-emerald-900 disabled:cursor-not-allowed disabled:opacity-60"
          >
            {isCreatingNewGame ? 'Criando nova partida...' : 'Jogar de novo'}
          </button>
          <Link
            to="/"
            className="rounded-xl border border-stone-300 bg-white px-5 py-3 text-sm font-semibold text-stone-800 transition hover:bg-stone-50"
          >
            Voltar ao início
          </Link>
          <Link
            to="/gallery"
            className="rounded-xl border border-emerald-700/30 bg-white px-5 py-3 text-sm font-semibold text-emerald-900 transition hover:bg-emerald-50"
          >
            Explorar galeria
          </Link>
        </div>
      </section>

      {/* Estatísticas da partida vindas do GET /history */}
      <section
        aria-label="Estatísticas da partida"
        className="rounded-2xl border border-stone-200 bg-white p-5 shadow-sm"
      >
        <h2 className="text-lg font-bold text-stone-900">Estatísticas da partida</h2>

        {historyLoading && (
          <p role="status" className="mt-3 text-sm text-stone-600">
            Carregando estatísticas e histórico de rodadas...
          </p>
        )}

        {historyError && (
          <div className="mt-3">
            <ErrorBanner
              title="Não foi possível carregar o histórico"
              message={historyError}
            />
          </div>
        )}

        {history && (
          <div className="mt-4 space-y-5">
            <dl className="grid grid-cols-2 gap-3 sm:grid-cols-5">
              <div className="rounded-xl bg-stone-50 p-3 text-center">
                <dt className="text-xs text-stone-600">Rodadas jogadas</dt>
                <dd className="mt-1 text-xl font-extrabold text-stone-900">
                  {history.totalRounds} / {history.maxRounds}
                </dd>
              </div>
              <div className="rounded-xl bg-emerald-50 p-3 text-center">
                <dt className="text-xs text-emerald-900">Suas vitórias</dt>
                <dd className="mt-1 text-xl font-extrabold text-emerald-950">
                  {history.playerWins}
                </dd>
              </div>
              <div className="rounded-xl bg-rose-50 p-3 text-center">
                <dt className="text-xs text-rose-900">Vitórias do CPU</dt>
                <dd className="mt-1 text-xl font-extrabold text-rose-950">
                  {history.cpuWins}
                </dd>
              </div>
              <div className="rounded-xl bg-amber-50 p-3 text-center">
                <dt className="text-xs text-amber-900">Empates</dt>
                <dd className="mt-1 text-xl font-extrabold text-amber-950">
                  {history.draws}
                </dd>
              </div>
              <div className="col-span-2 rounded-xl bg-yellow-50 p-3 text-center sm:col-span-1">
                <dt className="text-xs text-amber-900">Super Trunfo</dt>
                <dd className="mt-1 text-xl font-extrabold text-amber-950">
                  {history.superTrumpRounds}
                </dd>
              </div>
            </dl>

            {history.rounds.length > 0 && (
              <div>
                <h3 className="text-sm font-bold text-stone-800">
                  Histórico de rodadas ({history.rounds.length})
                </h3>
                <div className="mt-2 overflow-x-auto rounded-xl border border-stone-200">
                  <table className="min-w-full divide-y divide-stone-200 text-left text-xs sm:text-sm">
                    <thead className="bg-stone-50 text-stone-700">
                      <tr>
                        <th scope="col" className="px-3 py-2 font-semibold">#</th>
                        <th scope="col" className="px-3 py-2 font-semibold">Sua carta</th>
                        <th scope="col" className="px-3 py-2 font-semibold">CPU</th>
                        <th scope="col" className="px-3 py-2 font-semibold">Atributo</th>
                        <th scope="col" className="px-3 py-2 font-semibold">Placar</th>
                        <th scope="col" className="px-3 py-2 font-semibold">Resultado</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-stone-100 bg-white">
                      {history.rounds.map((r) => (
                        <tr key={r.roundNumber}>
                          <td className="px-3 py-2 font-semibold text-stone-600">
                            {r.roundNumber}
                          </td>
                          <td className="px-3 py-2">
                            <span className="font-semibold">{r.playerCardCode}</span>{' '}
                            <span className="text-stone-600">{r.playerCardName}</span>
                          </td>
                          <td className="px-3 py-2">
                            <span className="font-semibold">{r.cpuCardCode}</span>{' '}
                            <span className="text-stone-600">{r.cpuCardName}</span>
                          </td>
                          <td className="px-3 py-2 text-stone-700">
                            {r.chosenAttributeName}
                            {r.decidedBySuperTrump && (
                              <span className="ml-1.5 rounded bg-amber-200 px-1.5 py-0.5 text-[10px] font-bold text-amber-950">
                                ST
                              </span>
                            )}
                          </td>
                          <td className="px-3 py-2 whitespace-nowrap text-stone-800">
                            {formatAttributeValue(
                              r.playerValue,
                              r.chosenAttributeCode,
                              r.chosenAttributeUnit,
                              { compact: true },
                            )}{' '}
                            ×{' '}
                            {formatAttributeValue(
                              r.cpuValue,
                              r.chosenAttributeCode,
                              r.chosenAttributeUnit,
                              { compact: true },
                            )}
                          </td>
                          <td className="px-3 py-2 font-semibold whitespace-nowrap">
                            {r.result === 'PLAYER_WIN' && (
                              <span className="text-emerald-800">Você</span>
                            )}
                            {r.result === 'CPU_WIN' && (
                              <span className="text-rose-800">Computador</span>
                            )}
                            {r.result === 'DRAW' && (
                              <span className="text-amber-800">Empate</span>
                            )}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            )}
          </div>
        )}
      </section>
    </div>
  );
}
