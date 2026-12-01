import type {
  CardResponse,
  CreateGameRequest,
  DeckDetailResponse,
  DeckSummaryResponse,
  GameHistoryResponse,
  GameStateResponse,
  PlayRoundRequest,
  ProblemDetail,
  RoundResponse,
} from './types';

const DEFAULT_API_URL = 'http://localhost:8080';

/**
 * Normaliza a URL base removendo barras extras no fim para compor caminhos /api/... com segurança.
 */
export function getApiBaseUrl(): string {
  const configured = import.meta.env.VITE_API_URL?.trim();
  const base = configured && configured.length > 0 ? configured : DEFAULT_API_URL;
  return base.replace(/\/+$/, '');
}

/**
 * Erro estruturado retornado pelo cliente HTTP, preservando o ProblemDetail da API.
 */
export class ApiError extends Error {
  readonly status: number;
  readonly problem?: ProblemDetail;

  constructor(message: string, status: number, problem?: ProblemDetail) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.problem = problem;
  }
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const url = `${getApiBaseUrl()}${path}`;
  let response: Response;

  try {
    response = await fetch(url, {
      ...init,
      headers: {
        Accept: 'application/json, application/problem+json',
        ...(init?.body ? { 'Content-Type': 'application/json' } : {}),
        ...init?.headers,
      },
    });
  } catch {
    throw new ApiError(
      'Não foi possível conectar ao servidor da API. Verifique se o back-end está rodando.',
      0,
    );
  }

  if (!response.ok) {
    let problem: ProblemDetail | undefined;
    try {
      const contentType = response.headers.get('content-type') ?? '';
      if (contentType.includes('json')) {
        problem = (await response.json()) as ProblemDetail;
      }
    } catch {
      // Mantém mensagem genérica caso o corpo não seja JSON válido
    }

    const fieldErrorMessages = problem?.errors
      ? Object.values(problem.errors).join(' ')
      : '';
    const message =
      fieldErrorMessages ||
      problem?.detail ||
      problem?.title ||
      `Erro inesperado na comunicação com a API (HTTP ${response.status}).`;

    throw new ApiError(message, response.status, problem);
  }

  return (await response.json()) as T;
}

export const apiClient = {
  listDecks(): Promise<DeckSummaryResponse[]> {
    return request<DeckSummaryResponse[]>('/api/decks');
  },

  getDeck(deckId: number): Promise<DeckDetailResponse> {
    return request<DeckDetailResponse>(`/api/decks/${deckId}`);
  },

  listDeckCards(deckId: number): Promise<CardResponse[]> {
    return request<CardResponse[]>(`/api/decks/${deckId}/cards`);
  },

  getCard(cardId: number): Promise<CardResponse> {
    return request<CardResponse>(`/api/cards/${cardId}`);
  },

  createGame(payload: CreateGameRequest): Promise<GameStateResponse> {
    return request<GameStateResponse>('/api/games', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  getGameState(gameId: number): Promise<GameStateResponse> {
    return request<GameStateResponse>(`/api/games/${gameId}`);
  },

  playRound(gameId: number, payload: PlayRoundRequest): Promise<RoundResponse> {
    return request<RoundResponse>(`/api/games/${gameId}/rounds`, {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  getGameHistory(gameId: number): Promise<GameHistoryResponse> {
    return request<GameHistoryResponse>(`/api/games/${gameId}/history`);
  },
};
