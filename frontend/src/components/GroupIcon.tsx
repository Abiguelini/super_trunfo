interface GroupIconProps {
  group: string;
  className?: string;
}

/**
 * Ícones vetoriais simples e próprios por grupo (sem dependência externa de ícones):
 * A = pata (Mamíferos Terrestres)
 * B = ondas (Fauna Aquática e Marinha)
 * C = silhueta/escamas (Répteis e Peixes)
 * D = asa/pena (Aves)
 */
export function GroupIcon({ group, className = 'h-5 w-5' }: GroupIconProps) {
  const normalized = group.toUpperCase();

  if (normalized === 'A') {
    return (
      <svg
        viewBox="0 0 24 24"
        fill="currentColor"
        className={className}
        aria-hidden="true"
      >
        <circle cx="7.5" cy="8.5" r="2.1" />
        <circle cx="12" cy="6.5" r="2.1" />
        <circle cx="16.5" cy="8.5" r="2.1" />
        <circle cx="19" cy="12.5" r="1.8" />
        <path d="M12 11.2c-3.1 0-5.4 2.3-5.4 4.8 0 1.8 1.4 3 3.2 3 1 0 1.6-.4 2.2-.4s1.2.4 2.2.4c1.8 0 3.2-1.2 3.2-3 0-2.5-2.3-4.8-5.4-4.8Z" />
      </svg>
    );
  }

  if (normalized === 'B') {
    return (
      <svg
        viewBox="0 0 24 24"
        fill="none"
        stroke="currentColor"
        strokeWidth="2.2"
        strokeLinecap="round"
        strokeLinejoin="round"
        className={className}
        aria-hidden="true"
      >
        <path d="M2 9.5c2 0 2-2 4-2s2 2 4 2 2-2 4-2 2 2 4 2 2-2 4-2" />
        <path d="M2 14.5c2 0 2-2 4-2s2 2 4 2 2-2 4-2 2 2 4 2 2-2 4-2" />
        <path d="M4 19c1.8 0 1.8-1.5 3.6-1.5S9.4 19 11.2 19s1.8-1.5 3.6-1.5S16.6 19 18.4 19 20 17.5 22 17.5" />
      </svg>
    );
  }

  if (normalized === 'C') {
    return (
      <svg
        viewBox="0 0 24 24"
        fill="none"
        stroke="currentColor"
        strokeWidth="2"
        strokeLinecap="round"
        strokeLinejoin="round"
        className={className}
        aria-hidden="true"
      >
        <path d="M12 3c5 0 8.5 3.7 8.5 8.5S17 20 12 20s-8.5-3.7-8.5-8.5S7 3 12 3Z" />
        <path d="M12 3v17" />
        <path d="M5.5 9.5h13" />
        <path d="M5.5 14.5h13" />
      </svg>
    );
  }

  if (normalized === 'D') {
    return (
      <svg
        viewBox="0 0 24 24"
        fill="none"
        stroke="currentColor"
        strokeWidth="2"
        strokeLinecap="round"
        strokeLinejoin="round"
        className={className}
        aria-hidden="true"
      >
        <path d="M20.5 4.5C14 4.5 8 8.2 5 15.5l-1.5 4 4-1.5C14.8 15 19.5 10.5 20.5 4.5Z" />
        <path d="M5 19.5 15.5 9" />
      </svg>
    );
  }

  return (
    <svg
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="2"
      strokeLinecap="round"
      strokeLinejoin="round"
      className={className}
      aria-hidden="true"
    >
      <path d="M12 3c4.5 2 7 6 7 11a7 7 0 0 1-14 0c0-5 2.5-9 7-11Z" />
      <path d="M12 7v12" />
    </svg>
  );
}
