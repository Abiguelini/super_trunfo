interface ErrorBannerProps {
  title?: string;
  message: string;
  variant?: 'error' | 'warning';
  onDismiss?: () => void;
}

export function ErrorBanner({
  title,
  message,
  variant = 'error',
  onDismiss,
}: ErrorBannerProps) {
  const styles =
    variant === 'warning'
      ? 'border-amber-400 bg-amber-50 text-amber-950'
      : 'border-red-300 bg-red-50 text-red-950';

  return (
    <div
      role="alert"
      className={`flex items-start justify-between gap-3 rounded-xl border px-4 py-3 text-sm shadow-sm ${styles}`}
    >
      <div>
        {title && <p className="font-semibold">{title}</p>}
        <p className={title ? 'mt-0.5' : ''}>{message}</p>
      </div>
      {onDismiss && (
        <button
          type="button"
          onClick={onDismiss}
          className="rounded-md px-2 py-1 text-xs font-semibold hover:bg-black/5 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-stone-700"
          aria-label="Fechar aviso"
        >
          Fechar
        </button>
      )}
    </div>
  );
}
