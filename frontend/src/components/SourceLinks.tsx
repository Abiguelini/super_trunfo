import { parseSources } from '../utils/parseSources';

interface SourceLinksProps {
  source: string | null | undefined;
  className?: string;
}

/**
 * Renderiza fontes no formato "Nome - URL" (incluindo múltiplas separadas por " | ")
 * como links seguros clicáveis, ou apenas texto quando não houver URL.
 */
export function SourceLinks({ source, className = '' }: SourceLinksProps) {
  const parsed = parseSources(source);

  if (parsed.length === 0) {
    return null;
  }

  return (
    <span className={`inline-flex flex-wrap items-center gap-x-2 gap-y-1 ${className}`}>
      {parsed.map((item, index) => (
        <span key={`${item.label}-${item.url ?? index}`} className="inline-flex items-center gap-1">
          {index > 0 && (
            <span aria-hidden="true" className="text-stone-400">
              •
            </span>
          )}
          {item.url ? (
            <a
              href={item.url}
              target="_blank"
              rel="noopener noreferrer"
              className="underline decoration-emerald-700/60 underline-offset-2 hover:text-emerald-900 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-emerald-700"
            >
              {item.label}
              <span className="sr-only"> (abre em nova aba)</span>
            </a>
          ) : (
            <span>{item.label}</span>
          )}
        </span>
      ))}
    </span>
  );
}
