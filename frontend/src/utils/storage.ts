const LAST_GAME_ID_KEY = 'eco-supertrunfo:last-game-id';

export function getLastGameId(): number | null {
  try {
    const raw = window.localStorage.getItem(LAST_GAME_ID_KEY);
    if (!raw) {
      return null;
    }
    const parsed = Number.parseInt(raw, 10);
    return Number.isInteger(parsed) && parsed > 0 ? parsed : null;
  } catch {
    return null;
  }
}

export function saveLastGameId(gameId: number): void {
  try {
    window.localStorage.setItem(LAST_GAME_ID_KEY, String(gameId));
  } catch {
    // Ignora erros de privacidade/quota do navegador
  }
}

export function clearLastGameId(): void {
  try {
    window.localStorage.removeItem(LAST_GAME_ID_KEY);
  } catch {
    // Ignora erros de privacidade/quota do navegador
  }
}
