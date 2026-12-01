/**
 * Representa uma fonte bibliográfica já separada em rótulo legível e URL opcional.
 */
export interface ParsedSource {
  label: string;
  url: string | null;
}

const HTTP_URL_REGEX = /https?:\/\/\S+/i;

/**
 * Remove pontuação final acidental que não faz parte da URL (ex.: ponto, vírgula ou parêntese solto).
 */
function sanitizeTrailingUrlPunctuation(rawUrl: string): string {
  let cleaned = rawUrl.trim();
  while (/[.,;]$/.test(cleaned)) {
    cleaned = cleaned.slice(0, -1);
  }
  while (cleaned.endsWith(')') && !cleaned.includes('(')) {
    cleaned = cleaned.slice(0, -1);
  }
  return cleaned;
}

/**
 * Separa textos no formato "Nome - URL" (incluindo múltiplas fontes separadas por " | ")
 * em uma lista estruturada segura para renderização.
 * - Aceita apenas URLs http:// ou https:// (ignora esquemas perigosos).
 * - Quando não houver URL, retorna url: null com o texto preservado em label.
 */
export function parseSources(rawSource: string | null | undefined): ParsedSource[] {
  if (!rawSource || rawSource.trim().length === 0) {
    return [];
  }

  const segments = rawSource
    .split('|')
    .map((segment) => segment.trim())
    .filter((segment) => segment.length > 0);

  return segments.map((segment) => {
    const match = segment.match(HTTP_URL_REGEX);
    if (!match || match.index === undefined) {
      return { label: segment, url: null };
    }

    const url = sanitizeTrailingUrlPunctuation(match[0]);
    const beforeUrl = segment
      .slice(0, match.index)
      .replace(/[\s\-–—:]+$/u, '')
      .trim();

    const afterUrl = segment
      .slice(match.index + match[0].length)
      .replace(/^[\s\-–—:]+/u, '')
      .trim();

    let label = beforeUrl;
    if (label && afterUrl) {
      label = `${label} (${afterUrl})`;
    } else if (!label && afterUrl) {
      label = afterUrl;
    } else if (!label) {
      try {
        label = new URL(url).hostname.replace(/^www\./, '');
      } catch {
        label = url;
      }
    }

    return { label, url };
  });
}
