/**
 * Tipos TypeScript fiéis aos DTOs reais do back-end Spring Boot (Fases 2 e 4).
 * Conferidos diretamente nos records Java e contratos da API.
 */

export type GameStatus = 'IN_PROGRESS' | 'FINISHED' | 'ABANDONED';

export type TurnOwner = 'PLAYER' | 'CPU';

export type CpuDifficulty = 'EASY' | 'NORMAL';

export type RoundResult = 'PLAYER_WIN' | 'CPU_WIN' | 'DRAW';

/**
 * Motivos reais definidos no enum Java com.ecosupertrunfo.domain.FinishReason:
 * - CARDS_DEPLETED: um dos lados perdeu a última carta em rodada com vencedor
 * - TIE_ON_LAST_CARD: um (ou ambos) empatou com a última carta sem cartas para desempatar
 * - MAX_ROUNDS_REACHED: limite configurável maxRounds atingido
 */
export type FinishReason =
  | 'CARDS_DEPLETED'
  | 'TIE_ON_LAST_CARD'
  | 'MAX_ROUNDS_REACHED';

export interface DeckSummaryResponse {
  id: number;
  code: string;
  name: string;
  description: string;
  superTrumpDefeatedByGroup: string;
  cardCount: number;
}

export interface AttributeResponse {
  id: number;
  code: string;
  name: string;
  unit: string;
  higherWins: boolean;
  displayOrder: number;
}

export interface DeckDetailResponse {
  id: number;
  code: string;
  name: string;
  description: string;
  superTrumpDefeatedByGroup: string;
  cardCount: number;
  attributes: AttributeResponse[];
}

export interface CardAttributeValueResponse {
  attributeId: number;
  code: string;
  name: string;
  unit: string;
  higherWins: boolean;
  displayOrder: number;
  value: number;
  source: string;
}

export interface CardResponse {
  id: number;
  deckId: number;
  code: string;
  group: string;
  name: string;
  scientificName: string;
  category: string;
  imageUrl: string;
  superTrump: boolean;
  funFact: string;
  funFactSource: string;
  attributes: CardAttributeValueResponse[];
}

export interface CreateGameRequest {
  deckId: number;
  playerNickname?: string;
  maxRounds?: number;
  difficulty?: CpuDifficulty;
}

export interface PlayRoundRequest {
  attributeId?: number | null;
  expectedRoundNumber?: number;
}

export interface GameStateResponse {
  gameId: number;
  deckId: number;
  deckName: string;
  playerNickname: string;
  difficulty: CpuDifficulty;
  status: GameStatus;
  currentTurn: TurnOwner;
  winner: TurnOwner | null;
  finishReason: FinishReason | null;
  superTrumpDefeatedByGroup: string;
  roundCount: number;
  maxRounds: number;
  playerCardCount: number;
  cpuCardCount: number;
  tiePileSize: number;
  playerTopCard: CardResponse | null;
}

export interface RoundResponse {
  roundNumber: number;
  turnOwner: TurnOwner;
  chosenAttribute: AttributeResponse;
  playerCard: CardResponse;
  cpuCard: CardResponse;
  playerValue: number;
  cpuValue: number;
  result: RoundResult;
  decidedBySuperTrump: boolean;
  winnerFunFact: string | null;
  winnerFunFactSource: string | null;
  tiePileSizeAfter: number;
  gameState: GameStateResponse;
}

export interface GameRoundSummaryResponse {
  roundNumber: number;
  turnOwner: TurnOwner;
  playerCardCode: string;
  playerCardName: string;
  cpuCardCode: string;
  cpuCardName: string;
  chosenAttributeCode: string;
  chosenAttributeName: string;
  chosenAttributeUnit: string;
  playerValue: number;
  cpuValue: number;
  result: RoundResult;
  decidedBySuperTrump: boolean;
  tiePileSizeAfter: number;
  createdAt: string;
}

export interface GameHistoryResponse {
  gameId: number;
  deckId: number;
  deckName: string;
  playerNickname: string;
  difficulty: CpuDifficulty;
  status: GameStatus;
  winner: TurnOwner | null;
  finishReason: FinishReason | null;
  totalRounds: number;
  maxRounds: number;
  playerWins: number;
  cpuWins: number;
  draws: number;
  superTrumpRounds: number;
  createdAt: string;
  finishedAt: string | null;
  rounds: GameRoundSummaryResponse[];
}

/**
 * Formato RFC 7807 (application/problem+json) devolvido pelo GlobalExceptionHandler.
 */
export interface ProblemDetail {
  type?: string;
  title?: string;
  status?: number;
  detail?: string;
  instance?: string;
  errors?: Record<string, string>;
}
