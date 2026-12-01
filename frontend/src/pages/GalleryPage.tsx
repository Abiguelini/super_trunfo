import { useEffect, useState } from 'react';
import { ApiError, apiClient } from '../api/client';
import type { CardResponse } from '../api/types';
import { CardView } from '../components/CardView';
import { ErrorBanner } from '../components/ErrorBanner';
import { GroupIcon } from '../components/GroupIcon';
import { SourceLinks } from '../components/SourceLinks';
import { GROUP_THEMES, getGroupTheme } from '../utils/groupTheme';

const DEFAULT_DECK_ID = 1;
const GROUP_FILTERS = ['ALL', 'A', 'B', 'C', 'D'] as const;
type GroupFilter = (typeof GROUP_FILTERS)[number];

export function GalleryPage() {
  const [cards, setCards] = useState<CardResponse[]>([]);
  const [selectedGroup, setSelectedGroup] = useState<GroupFilter>('ALL');
  const [selectedCard, setSelectedCard] = useState<CardResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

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

  // Permite fechar o modal de detalhes com a tecla Escape
  useEffect(() => {
    if (!selectedCard) return;

    function handleKeyDown(event: KeyboardEvent) {
      if (event.key === 'Escape') {
        setSelectedCard(null);
      }
    }

    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [selectedCard]);

  const filteredCards =
    selectedGroup === 'ALL'
      ? cards
      : cards.filter((card) => card.group.toUpperCase() === selectedGroup);

  return (
    <div className="space-y-6">
      <header className="space-y-2">
        <h1 className="text-2xl font-extrabold text-stone-900 sm:text-3xl">
          Galeria de Cartas
        </h1>
        <p className="text-sm text-stone-600">
          Explore as {cards.length || 32} espécies do baralho{' '}
          <strong>Animais Ameaçados do Brasil</strong>, filtre por grupo e clique em uma carta
          para ver seus dados completos e fontes oficiais.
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
              className={`inline-flex cursor-pointer items-center gap-1.5 rounded-full px-3.5 py-2 text-xs font-bold transition focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-emerald-800 sm:text-sm ${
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
                  onClick={() => setSelectedCard(card)}
                  className={`flex h-full w-full cursor-pointer flex-col overflow-hidden rounded-2xl border-2 bg-white text-left shadow-sm transition hover:-translate-y-0.5 hover:shadow-md focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-emerald-800 ${
                    card.superTrump ? 'border-amber-500' : 'border-stone-200'
                  }`}
                >
                  <div className={`${theme.headerBg} px-4 py-3 text-white`}>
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
                    <h2 className="mt-1.5 text-base font-bold">{card.name}</h2>
                    <p className="text-xs italic text-white/85">{card.scientificName}</p>
                  </div>

                  <div className="flex flex-1 flex-col justify-between p-4">
                    <p className="line-clamp-3 text-xs leading-relaxed text-stone-700">
                      {card.funFact}
                    </p>
                    <span className="mt-3 text-xs font-bold text-emerald-800">
                      Ver atributos e fontes →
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
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4"
          onClick={(e) => {
            if (e.target === e.currentTarget) {
              setSelectedCard(null);
            }
          }}
        >
          <div className="max-h-[90vh] w-full max-w-xl overflow-y-auto rounded-3xl bg-stone-50 p-4 shadow-2xl sm:p-6">
            <div className="mb-3 flex items-center justify-between gap-3">
              <h2
                id="gallery-card-dialog-title"
                className="text-base font-bold text-stone-900"
              >
                Detalhes da carta {selectedCard.code}
              </h2>
              <button
                type="button"
                onClick={() => setSelectedCard(null)}
                className="cursor-pointer rounded-lg border border-stone-300 bg-white px-3 py-1.5 text-xs font-bold text-stone-800 hover:bg-stone-100 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-emerald-800"
              >
                Fechar
              </button>
            </div>

            <CardView card={selectedCard} showAttributeSources />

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
