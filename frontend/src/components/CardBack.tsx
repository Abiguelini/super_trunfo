interface CardBackProps {
  cardCount?: number;
  label?: string;
}

/**
 * Verso estilizado da carta do computador (usado na mesa e na animação de virar).
 */
export function CardBack({
  cardCount,
  label = 'Carta do Computador',
}: CardBackProps) {
  return (
    <div
      className="flex min-h-[420px] flex-col items-center justify-between rounded-2xl border-2 border-emerald-900 bg-gradient-to-br from-emerald-950 via-emerald-900 to-stone-900 p-6 text-center text-stone-100 shadow-lg"
      aria-label={label}
    >
      <div className="flex w-full items-center justify-between text-xs font-semibold tracking-wider text-emerald-200/90 uppercase">
        <span>Eco Super Trunfo</span>
        <span>CPU</span>
      </div>

      <div className="my-6 flex flex-col items-center gap-4">
        <div className="flex h-24 w-24 items-center justify-center rounded-full border-2 border-emerald-400/50 bg-emerald-800/50 shadow-inner">
          <svg
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            strokeWidth="1.8"
            className="h-12 w-12 text-emerald-200"
            aria-hidden="true"
          >
            <path d="M12 3c5 2.2 8 6.4 8 11.5a8 8 0 0 1-16 0C4 9.4 7 5.2 12 3Z" />
            <path d="M12 7v12" />
            <path d="M12 12c2.2-1.2 3.8-2.8 4.8-4.4" />
            <path d="M12 15c-2.2-1-3.8-2.5-4.8-4" />
          </svg>
        </div>
        <div>
          <p className="text-lg font-bold tracking-wide text-stone-50">
            Carta Oculta
          </p>
          <p className="mt-1 text-sm text-emerald-200/90">
            Revelada somente após o encerramento da rodada
          </p>
        </div>
      </div>

      <div className="w-full rounded-xl border border-emerald-700/60 bg-emerald-950/60 px-4 py-2 text-xs text-emerald-100">
        {typeof cardCount === 'number'
          ? `${cardCount} ${cardCount === 1 ? 'carta restante' : 'cartas restantes'} na mão do computador`
          : 'Aguardando revelação'}
      </div>
    </div>
  );
}
