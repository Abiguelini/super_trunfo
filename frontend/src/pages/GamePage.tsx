import { useCallback, useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { ApiError, apiClient } from '../api/client';
import type { GameHistoryResponse, GameStateResponse, RoundResponse } from '../api/types';
import { ErrorBanner } from '../components/ErrorBanner';
import { GameFinished } from '../components/GameFinished';
import { GameTable } from '../components/GameTable';
import { RoundResultPanel } from '../components/RoundResultPanel';
import { clearLastGameId, saveLastGameId } from '../utils/storage';

/**
 * Orquestrador da tela de partida (/games/:gameId).
 * Não contém regras de jogo: apenas busca estado, envia escolhas para a API,
 * trata erros/409 e delega a renderização para GameTable, RoundResultPanel e GameFinished.
 */
export function GamePage() {
  const { gameId: gameIdParam } = useParams<{ gameId: string }>();
  const navigate = useNavigate();
  const parsedGameId = gameIdParam ? Number.parseInt(gameIdParam, 10) : NaN;
  const isValidGameId = Number.isInteger(parsedGameId) && parsedGameId > 0;

  const [gameState, setGameState] = useState<GameStateResponse | null>(null);
  const [lastRound, setLastRound] = useState<RoundResponse | null>(null);
  const [history, setHistory] = useState<GameHistoryResponse | null>(null);

  const [loading, setLoading] = useState(true);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [isCreatingNewGame, setIsCreatingNewGame] = useState(false);
  const [historyLoading, setHistoryLoading] = useState(false);

  const [error, setError] = useState<string | null>(null);
  const [conflictNotice, setConflictNotice] = useState<string | null>(null);
  const [historyError, setHistoryError] = useState<string | null>(null);

  const loadGameState = useCallback(async (id: number) => {
    setLoading(true);
    setError(null);
    try {
      const state = await apiClient.getGameState(id);
      setGameState(state);
      saveLastGameId(state.gameId);
    } catch (err) {
      if (err instanceof ApiError && err.status === 404) {
        clearLastGameId();
      }
      setError(
        err instanceof ApiError
          ? err.message
          : 'Não foi possível carregar o estado da partida.',
      );
      setGameState(null);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    setLastRound(null);
    setHistory(null);
    setConflictNotice(null);
    setHistoryError(null);

    if (!isValidGameId) {
      setLoading(false);
      setGameState(null);
      setError('Identificador de partida inválido.');
      return;
    }

    void loadGameState(parsedGameId);
  }, [isValidGameId, parsedGameId, loadGameState]);

  // Carrega estatísticas/histórico automaticamente ao entrar na tela de fim de partida
  useEffect(() => {
    if (!gameState || gameState.status !== 'FINISHED' || lastRound !== null) {
      return;
    }

    let active = true;
    async function fetchHistory(id: number) {
      setHistoryLoading(true);
      setHistoryError(null);
      try {
        const data = await apiClient.getGameHistory(id);
        if (active) {
          setHistory(data);
        }
      } catch (err) {
        if (active) {
          setHistoryError(
            err instanceof ApiError
              ? err.message
              : 'Não foi possível carregar o histórico da partida.',
          );
        }
      } finally {
        if (active) {
          setHistoryLoading(false);
        }
      }
    }

    void fetchHistory(gameState.gameId);
    return () => {
      active = false;
    };
  }, [gameState, lastRound]);

  async function submitRound(attributeId?: number) {
    if (!gameState || isSubmitting) {
      return;
    }

    setIsSubmitting(true);
    setError(null);
    setConflictNotice(null);

    // Envia sempre expectedRoundNumber = roundCount + 1 para evitar jogada duplicada
    const expectedRoundNumber = gameState.roundCount + 1;
    const payload =
      attributeId !== undefined
        ? { attributeId, expectedRoundNumber }
        : { expectedRoundNumber };

    try {
      const round = await apiClient.playRound(gameState.gameId, payload);
      setLastRound(round);
      setGameState(round.gameState);
    } catch (err) {
      if (err instanceof ApiError && err.status === 409) {
        setConflictNotice(
          `${err.message} O estado da partida foi recarregado automaticamente.`,
        );
        setLastRound(null);
        try {
          const freshState = await apiClient.getGameState(gameState.gameId);
          setGameState(freshState);
        } catch (refreshErr) {
          setError(
            refreshErr instanceof ApiError
              ? refreshErr.message
              : 'Conflito detectado e não foi possível recarregar o estado da partida.',
          );
        }
      } else {
        setError(
          err instanceof ApiError
            ? err.message
            : 'Erro ao processar a rodada. Tente novamente.',
        );
      }
    } finally {
      setIsSubmitting(false);
    }
  }

  async function handlePlayAgain() {
    if (!gameState || isCreatingNewGame) {
      return;
    }

    setIsCreatingNewGame(true);
    setError(null);
    try {
      const created = await apiClient.createGame({
        deckId: gameState.deckId,
        playerNickname: gameState.playerNickname,
        maxRounds: gameState.maxRounds,
        difficulty: gameState.difficulty,
      });
      saveLastGameId(created.gameId);
      navigate(`/games/${created.gameId}`);
    } catch (err) {
      setError(
        err instanceof ApiError
          ? err.message
          : 'Não foi possível criar uma nova partida.',
      );
    } finally {
      setIsCreatingNewGame(false);
    }
  }

  if (loading) {
    return (
      <div
        role="status"
        aria-live="polite"
        className="space-y-4 rounded-2xl border border-stone-200 bg-white p-6 shadow-sm"
      >
        <div className="h-5 w-44 rounded bg-stone-200 motion-safe:animate-pulse" />
        <div className="grid grid-cols-3 gap-3">
          <div className="h-16 rounded-xl bg-stone-100 motion-safe:animate-pulse" />
          <div className="h-16 rounded-xl bg-stone-100 motion-safe:animate-pulse" />
          <div className="h-16 rounded-xl bg-stone-100 motion-safe:animate-pulse" />
        </div>
        <p className="text-center text-sm font-medium text-stone-600">
          Carregando partida...
        </p>
      </div>
    );
  }

  if (!gameState) {
    return (
      <div className="space-y-4">
        <ErrorBanner
          title="Partida indisponível"
          message={error ?? 'Não foi possível localizar esta partida.'}
        />
        <Link
          to="/"
          className="inline-block rounded-xl bg-emerald-800 px-5 py-2.5 text-sm font-bold text-white transition hover:bg-emerald-900"
        >
          Voltar ao início
        </Link>
      </div>
    );
  }

  return (
    <div className="space-y-5">
      {conflictNotice && (
        <ErrorBanner
          variant="warning"
          title="Estado sincronizado (conflito 409)"
          message={conflictNotice}
          onDismiss={() => setConflictNotice(null)}
        />
      )}

      {error && (
        <ErrorBanner
          title="Não foi possível concluir a ação"
          message={error}
          onDismiss={() => setError(null)}
        />
      )}

      {lastRound ? (
        <RoundResultPanel
          round={lastRound}
          onContinue={() => {
            setConflictNotice(null);
            setLastRound(null);
          }}
        />
      ) : gameState.status === 'FINISHED' ? (
        <GameFinished
          gameState={gameState}
          history={history}
          historyLoading={historyLoading}
          historyError={historyError}
          isCreatingNewGame={isCreatingNewGame}
          onPlayAgain={() => void handlePlayAgain()}
        />
      ) : (
        <GameTable
          gameState={gameState}
          isSubmitting={isSubmitting}
          onChooseAttribute={(attributeId) => void submitRound(attributeId)}
          onPlayCpuTurn={() => void submitRound()}
        />
      )}
    </div>
  );
}
