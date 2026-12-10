import { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { ApiError, apiClient } from '../api/client';
import type { CardResponse } from '../api/types';
import { CardView } from '../components/CardView';
import { ErrorBanner } from '../components/ErrorBanner';
import { GroupIcon } from '../components/GroupIcon';
import { SourceLinks } from '../components/SourceLinks';
import { getImageCredit } from '../data/imageCredits';
import { GROUP_THEMES, getGroupTheme } from '../utils/groupTheme';

const DEFAULT_DECK_ID = 1;
const GROUP_FILTERS = ['ALL', 'A', 'B', 'C', 'D'] as const;
type GroupFilter = (typeof GROUP_FILTERS)[number];

function GalleryCardThumbnail({ card }: { card: CardResponse }) {
  const theme = getGroupTheme(card.group);
  const imageCredit = getImageCredit(card.code);
  const hasRegisteredImage = imageCredit ? imageCredit.hasImage : Boolean(card.imageUrl);
  const shouldLoadImage = Boolean(card.imageUrl) && hasRegisteredImage;
  const imageKey = shouldLoadImage ? `${card.code}:${card.imageUrl}` : '';

  const imgRef = useRef<HTMLImageElement | null>(null);
  const [trackedImageKey, setTrackedImageKey] = useState(imageKey);
  const [status, setStatus] = useState<'loading' | 'loaded' | 'error'>(
    shouldLoadImage ? 'loading' : 'error',
  );

  if (trackedImageKey !== imageKey) {
    setTrackedImageKey(imageKey);
    setStatus(shouldLoadImage ? 'loading' : 'error');
  }

  useEffect(() => {
    if (!shouldLoadImage) {
      return;
    }
    const img = imgRef.current;
    if (img && img.complete && img.naturalWidth > 0) {
      setStatus('loaded');
    }
  }, [imageKey, shouldLoadImage]);

  const loaded = status === 'loaded';
  const failed = status === 'error';

  return (
    <div
      className={`relative aspect-[4/3] w-full overflow-hidden border-b border-stone-200 bg-gradient-to-br ${theme.fallbackBg}`}
    >
      {!loaded && (
        <div
          className={`flex h-full w-full flex-col items-center justify-center px-3 text-center ${theme.fallbackText}`}
        >
          <GroupIcon group={card.group} className="h-6 w-6 opacity-80" />
          <span className="mt-1 text-[11px] font-medium italic">{card.scientificName}</span>
          {!hasRegisteredImage && (
            <span className="mt-1.5 rounded-full bg-white/80 px-2.5 py-0.5 text-[10px] font-semibold">
              Foto livre indisponível
            </span>
          )}
        </div>
      )}
      {shouldLoadImage && !failed && (
        <img
          ref={imgRef}
          src={card.imageUrl}
          alt={`Miniatura de ${card.name}`}
          loading="lazy"
          onLoad={() => setStatus('loaded')}
          onError={() => setStatus('error')}
          className={`absolute inset-0 h-full w-full object-contain p-1 transition-opacity duration-200 motion-reduce:transition-none ${
            loaded ? 'opacity-100' : 'opacity-0'
          }`}
        />
      )}
    </div>
  );
}

export function GalleryPage() {
  const [cards, setCards] = useState<CardResponse[]>([]);
  const [selectedGroup, setSelectedGroup] = useState<GroupFilter>('ALL');
  const [selectedCard, setSelectedCard] = useState<CardResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const closeButtonRef = useRef<HTMLButtonElement | null>(null);
  const lastTriggerRef = useRef<HTMLButtonElement | null>(null);

  useEffect(() => {
    let active = true;

    async function loadCards() {
      setLoading(true);
      setError(null);
      try {
        const data = await apiClient.listDeckCards(DEFAULT_DECK_ID);
        if (active) {
          setCards(data);
        }
      } catch (err) {
        if (active) {
          setError(
            err instanceof ApiError
              ? err.message
              : 'Não foi possível carregar as cartas do baralho.',
          );
        }
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    }

    void loadCards();
    return () => {
      active = false;
    };
  }, []);

  // Acessibilidade do modal: foco inicial no botão Fechar, fechamento por Escape e retorno de foco
  useEffect(() => {
    if (!selectedCard) return;

    closeButtonRef.current?.focus();

    function handleKeyDown(event: KeyboardEvent) {
      if (event.key === 'Escape') {
        setSelectedCard(null);
        lastTriggerRef.current?.focus();
      }
    }

    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [selectedCard]);

  function closeModal() {
    setSelectedCard(null);
    lastTriggerRef.current?.focus();
  }

  const filteredCards =
    selectedGroup === 'ALL'
      ? cards
      : cards.filter((card) => card.group.toUpperCase() === selectedGroup);

  const selectedImageCredit = selectedCard ? getImageCredit(selectedCard.code) : undefined;

  return (
    <div className="space-y-6">
      <header className="space-y-2">
        <h1 className="text-2xl font-extrabold text-stone-900 sm:text-3xl">
          Galeria de Cartas
        </h1>
        <p className="text-sm text-stone-600">
          Explore as {cards.length || 32} espécies do baralho{' '}
          <strong>Animais Ameaçados do Brasil</strong>, filtre por grupo e clique em uma carta
          para ver atributos, fontes científicas e créditos da imagem.
        </p>
      </header>

      {/* Filtros por grupo */}
      <div
        role="group"
        aria-label="Filtrar cartas por grupo"
        className="flex flex-wrap gap-2"
      >
        {GROUP_FILTERS.map((group) => {
          const isActive = selectedGroup === group;
          const label =
            group === 'ALL'
              ? `Todos (${cards.length})`
              : `Grupo ${group} — ${GROUP_THEMES[group]?.label ?? group}`;

          return (
            <button
              key={group}
              type="button"
              aria-pressed={isActive}
              onClick={() => setSelectedGroup(group)}
              className={`inline-flex cursor-pointer items-center gap-1.5 rounded-full px-3 py-1.5 text-xs font-bold transition focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-emerald-800 sm:px-3.5 sm:py-2 sm:text-sm ${
                isActive
                  ? 'bg-emerald-900 text-white shadow-sm'
                  : 'border border-stone-300 bg-white text-stone-800 hover:bg-stone-100'
              }`}
            >
              {group !== 'ALL' && <GroupIcon group={group} className="h-4 w-4" />}
              {label}
            </button>
          );
        })}
      </div>

      {loading && (
        <div
          role="status"
          aria-live="polite"
          className="rounded-2xl border border-stone-200 bg-white p-8 text-center text-sm text-stone-600"
        >
          Carregando as 32 cartas do baralho...
        </div>
      )}

      {error && <ErrorBanner title="Erro ao carregar galeria" message={error} />}

      {!loading && !error && (
        <ul className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {filteredCards.map((card) => {
            const theme = getGroupTheme(card.group);
            return (
              <li key={card.id}>
                <button
                  type="button"
                  onClick={(e) => {
                    lastTriggerRef.current = e.currentTarget;
                    setSelectedCard(card);
                  }}
                  className={`flex h-full w-full cursor-pointer flex-col overflow-hidden rounded-2xl border-2 bg-white text-left shadow-sm transition hover:-translate-y-0.5 hover:shadow-md focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-emerald-800 motion-reduce:transition-none motion-reduce:hover:translate-y-0 ${
                    card.superTrump ? 'border-amber-500' : 'border-stone-200'
                  }`}
                >
                  <div className={`${theme.headerBg} px-4 py-2.5 text-white`}>
                    <div className="flex items-center justify-between gap-2">
                      <span className="inline-flex items-center gap-1.5 text-xs font-bold">
                        <GroupIcon group={card.group} className="h-4 w-4" />
                        {card.code}
                      </span>
                      {card.superTrump && (
                        <span className="rounded-full bg-amber-300 px-2 py-0.5 text-[10px] font-extrabold text-amber-950 uppercase">
                          Super Trunfo
                        </span>
                      )}
                    </div>
                    <h2 className="mt-1 text-base font-bold">{card.name}</h2>
                    <p className="text-xs italic text-white/85">{card.scientificName}</p>
                  </div>

                  <GalleryCardThumbnail card={card} />

                  <div className="flex flex-1 flex-col justify-between p-3.5">
                    <p className="line-clamp-3 text-xs leading-relaxed text-stone-700">
                      {card.funFact}
                    </p>
                    <span className="mt-3 text-xs font-bold text-emerald-800">
                      Ver atributos, fontes e créditos →
                    </span>
                  </div>
                </button>
              </li>
            );
          })}
        </ul>
      )}

      {/* Modal de detalhes da carta selecionada */}
      {selectedCard && (
        <div
          role="dialog"
          aria-modal="true"
          aria-labelledby="gallery-card-dialog-title"
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-3 sm:p-4"
          onClick={(e) => {
            if (e.target === e.currentTarget) {
              closeModal();
            }
          }}
        >
          <div className="animate-fade-in max-h-[90vh] w-full max-w-xl overflow-y-auto rounded-3xl bg-stone-50 p-4 shadow-2xl sm:p-6">
            <div className="mb-3 flex items-center justify-between gap-3">
              <h2
                id="gallery-card-dialog-title"
                className="text-base font-bold text-stone-900"
              >
                Detalhes da carta {selectedCard.code}
              </h2>
              <button
                ref={closeButtonRef}
                type="button"
                onClick={closeModal}
                className="cursor-pointer rounded-lg border border-stone-300 bg-white px-3 py-1.5 text-xs font-bold text-stone-800 hover:bg-stone-100 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-emerald-800"
              >
                Fechar
              </button>
            </div>

            <CardView card={selectedCard} showAttributeSources />

            {/* Crédito da imagem (autor, licença e origem ou nota de ilustração) */}
            {selectedImageCredit && (
              <div className="mt-4 rounded-2xl border border-stone-200 bg-white p-4 text-xs text-stone-700">
                <p className="font-extrabold tracking-wider text-stone-600 uppercase">
                  Crédito da imagem
                </p>
                {selectedImageCredit.hasImage &&
                selectedImageCredit.mediaType === 'illustration' ? (
                  <div className="mt-1.5 space-y-1 leading-relaxed">
                    <p>
                      Tipo: <strong className="text-stone-900">Ilustração</strong> • Autor:{' '}
                      <strong className="text-stone-900">{selectedImageCredit.author}</strong> •
                      Licença/uso:{' '}
                      <strong className="text-stone-900">{selectedImageCredit.license}</strong>
                    </p>
                    <p>
                      {selectedImageCredit.note ??
                        'Ilustração gerada por IA, ilustrativa da espécie, não é uma fotografia.'}
                    </p>
                    <p className="text-stone-600">
                      As outras 31 cartas utilizam fotografias com licença livre do Wikimedia
                      Commons.
                    </p>
                  </div>
                ) : selectedImageCredit.hasImage ? (
                  <p className="mt-1.5 leading-relaxed">
                    Tipo: <strong className="text-stone-900">Fotografia</strong> • Autor:{' '}
                    <strong className="text-stone-900">{selectedImageCredit.author}</strong>{' '}
                    • Licença:{' '}
                    {selectedImageCredit.licenseUrl ? (
                      <a
                        href={selectedImageCredit.licenseUrl}
                        target="_blank"
                        rel="noopener noreferrer"
                        className="font-semibold text-emerald-900 underline decoration-emerald-700/60 underline-offset-2"
                      >
                        {selectedImageCredit.license}
                      </a>
                    ) : (
                      <strong className="text-stone-900">{selectedImageCredit.license}</strong>
                    )}
                    {selectedImageCredit.sourceUrl && (
                      <>
                        {' '}
                        •{' '}
                        <a
                          href={selectedImageCredit.sourceUrl}
                          target="_blank"
                          rel="noopener noreferrer"
                          className="font-semibold text-emerald-900 underline decoration-emerald-700/60 underline-offset-2"
                        >
                          Wikimedia Commons
                          <span className="sr-only"> (abre em nova aba)</span>
                        </a>
                      </>
                    )}
                    {' '}• Modificação: <strong className="text-stone-900">imagem redimensionada</strong>.
                  </p>
                ) : (
                  <p className="mt-1.5 leading-relaxed">
                    {selectedImageCredit.note ??
                      'Fallback visual por grupo (sem foto externa verificada).'}
                  </p>
                )}
                <p className="mt-2">
                  <Link
                    to="/credits"
                    onClick={() => setSelectedCard(null)}
                    className="font-semibold text-emerald-900 underline decoration-emerald-700/60 underline-offset-2"
                  >
                    Ver todos os créditos e licenças
                  </Link>
                </p>
              </div>
            )}

            <div className="mt-4 rounded-2xl border border-emerald-200 bg-white p-4">
              <p className="text-xs font-extrabold tracking-wider text-emerald-800 uppercase">
                Você sabia?
              </p>
              <p className="mt-1.5 text-sm leading-relaxed text-stone-800">
                {selectedCard.funFact}
              </p>
              <p className="mt-2 text-xs text-stone-600">
                Fonte: <SourceLinks source={selectedCard.funFactSource} />
              </p>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
