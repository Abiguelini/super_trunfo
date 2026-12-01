import { useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ApiError, apiClient } from '../api/client';
import type { CpuDifficulty, DeckSummaryResponse } from '../api/types';
import { ErrorBanner } from '../components/ErrorBanner';
import { getLastGameId, saveLastGameId } from '../utils/storage';

export function HomePage() {
  const navigate = useNavigate();
  const [decks, setDecks] = useState<DeckSummaryResponse[]>([]);
  const [selectedDeckId, setSelectedDeckId] = useState<number>(1);
  const [playerNickname, setPlayerNickname] = useState('');
  const [maxRoundsInput, setMaxRoundsInput] = useState('50');
  const [difficulty, setDifficulty] = useState<CpuDifficulty>('NORMAL');
  const [decksLoading, setDecksLoading] = useState(true);
  const [isCreating, setIsCreating] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [lastGameId] = useState<number | null>(() => getLastGameId());

  useEffect(() => {
    let active = true;

    async function loadDecks() {
      try {
        setDecksLoading(true);
        const data = await apiClient.listDecks();
        if (!active) return;
        setDecks(data);
        if (data.length > 0) {
          setSelectedDeckId(data[0].id);
        }
      } catch (err) {
        if (!active) return;
        setError(
          err instanceof ApiError
            ? err.message
            : 'Não foi possível carregar os baralhos disponíveis.',
        );
      } finally {
        if (active) {
          setDecksLoading(false);
        }
      }
    }

    void loadDecks();
    return () => {
      active = false;
    };
  }, []);

  const selectedDeck = decks.find((d) => d.id === selectedDeckId) ?? decks[0] ?? null;

  async function handleStartGame(event: FormEvent) {
    event.preventDefault();
    setError(null);

    const trimmedRounds = maxRoundsInput.trim();
    let parsedMaxRounds: number | undefined;
    if (trimmedRounds.length > 0) {
      const numeric = Number.parseInt(trimmedRounds, 10);
      if (!Number.isInteger(numeric) || numeric < 10 || numeric > 200) {
        setError('O limite de rodadas deve ser um número inteiro entre 10 e 200.');
        return;
      }
      parsedMaxRounds = numeric;
    }

    try {
      setIsCreating(true);
      const trimmedNickname = playerNickname.trim();
      const created = await apiClient.createGame({
        deckId: selectedDeckId,
        difficulty,
        ...(trimmedNickname ? { playerNickname: trimmedNickname } : {}),
        ...(parsedMaxRounds !== undefined ? { maxRounds: parsedMaxRounds } : {}),
      });
      saveLastGameId(created.gameId);
      navigate(`/games/${created.gameId}`);
    } catch (err) {
      setError(
        err instanceof ApiError
          ? err.message
          : 'Não foi possível iniciar a partida. Tente novamente.',
      );
    } finally {
      setIsCreating(false);
    }
  }

  return (
    <div className="space-y-8">
      {/* Destaque inicial */}
      <section className="rounded-3xl border border-emerald-900/15 bg-gradient-to-br from-emerald-950 via-emerald-900 to-stone-900 p-6 text-stone-50 shadow-lg sm:p-8">
        <span className="inline-block rounded-full bg-emerald-400/20 px-3 py-1 text-xs font-bold tracking-wider text-emerald-200 uppercase">
          Jogo Educativo Ambiental
        </span>
        <h1 className="mt-3 text-3xl leading-tight font-extrabold sm:text-4xl">
          Eco Super Trunfo
        </h1>
        <p className="mt-2 max-w-2xl text-sm leading-relaxed text-emerald-100/90 sm:text-base">
          Desafie o computador usando dados científicos reais da fauna brasileira ameaçada de
          extinção (Portaria MMA nº 148/2022) e descubra curiosidades verificadas a cada rodada.
        </p>

        {lastGameId && (
          <div className="mt-5 flex flex-wrap items-center gap-3">
            <Link
              to={`/games/${lastGameId}`}
              className="rounded-xl bg-amber-300 px-4 py-2.5 text-sm font-extrabold text-amber-950 shadow-sm transition hover:bg-amber-200 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-amber-200"
            >
              Continuar última partida (#{lastGameId})
            </Link>
          </div>
        )}
      </section>

      {error && (
        <ErrorBanner
          title="Atenção"
          message={error}
          onDismiss={() => setError(null)}
        />
      )}

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-5">
        {/* Formulário de Nova Partida */}
        <section
          aria-label="Configurar nova partida"
          className="rounded-2xl border border-stone-200 bg-white p-6 shadow-sm lg:col-span-3"
        >
          <h2 className="text-xl font-bold text-stone-900">Nova partida</h2>

          {decksLoading ? (
            <p role="status" className="mt-3 text-sm text-stone-600">
              Carregando baralho...
            </p>
          ) : (
            selectedDeck && (
              <div className="mt-3 rounded-xl border border-emerald-200 bg-emerald-50/70 p-4">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <p className="text-sm font-bold text-emerald-950">{selectedDeck.name}</p>
                  <span className="rounded-full bg-emerald-900 px-2.5 py-0.5 text-xs font-semibold text-white">
                    {selectedDeck.cardCount} cartas
                  </span>
                </div>
                <p className="mt-1 text-xs leading-relaxed text-emerald-900/90">
                  {selectedDeck.description}
                </p>
              </div>
            )
          )}

          <form onSubmit={handleStartGame} className="mt-5 space-y-4">
            <div>
              <label
                htmlFor="playerNickname"
                className="block text-sm font-semibold text-stone-800"
              >
                Seu apelido <span className="font-normal text-stone-500">(opcional)</span>
              </label>
              <input
                id="playerNickname"
                name="playerNickname"
                type="text"
                maxLength={60}
                value={playerNickname}
                onChange={(e) => setPlayerNickname(e.target.value)}
                placeholder="Anônimo"
                disabled={isCreating}
                className="mt-1.5 w-full rounded-xl border border-stone-300 bg-white px-3.5 py-2.5 text-sm text-stone-900 shadow-xs placeholder:text-stone-400 focus:border-emerald-700 focus:ring-2 focus:ring-emerald-700/20 focus:outline-none disabled:opacity-60"
              />
            </div>

            <div>
              <label
                htmlFor="maxRounds"
                className="block text-sm font-semibold text-stone-800"
              >
                Limite de rodadas{' '}
                <span className="font-normal text-stone-500">(opcional, 10 a 200)</span>
              </label>
              <input
                id="maxRounds"
                name="maxRounds"
                type="number"
                min={10}
                max={200}
                step={1}
                value={maxRoundsInput}
                onChange={(e) => setMaxRoundsInput(e.target.value)}
                disabled={isCreating}
                className="mt-1.5 w-full rounded-xl border border-stone-300 bg-white px-3.5 py-2.5 text-sm text-stone-900 shadow-xs focus:border-emerald-700 focus:ring-2 focus:ring-emerald-700/20 focus:outline-none disabled:opacity-60 sm:w-44"
              />
              <p className="mt-1 text-xs text-stone-500">
                Padrão: 50 rodadas. Ao atingir o limite, vence quem tiver mais cartas na mão.
              </p>
            </div>

            <fieldset className="space-y-2" disabled={isCreating}>
              <legend className="block text-sm font-semibold text-stone-800">
                Dificuldade do computador
              </legend>
              <div className="grid grid-cols-1 gap-2 sm:grid-cols-2">
                <label
                  className={`flex cursor-pointer items-start gap-2.5 rounded-xl border p-3 transition ${
                    difficulty === 'NORMAL'
                      ? 'border-emerald-700 bg-emerald-50 ring-1 ring-emerald-700/30'
                      : 'border-stone-200 bg-stone-50 hover:bg-stone-100'
                  }`}
                >
                  <input
                    type="radio"
                    name="difficulty"
                    value="NORMAL"
                    checked={difficulty === 'NORMAL'}
                    onChange={() => setDifficulty('NORMAL')}
                    className="mt-0.5 accent-emerald-800"
                  />
                  <span>
                    <span className="block text-sm font-bold text-stone-900">
                      Normal (padrão)
                    </span>
                    <span className="block text-xs text-stone-600">
                      Escolhe o atributo relativamente mais forte da carta.
                    </span>
                  </span>
                </label>

                <label
                  className={`flex cursor-pointer items-start gap-2.5 rounded-xl border p-3 transition ${
                    difficulty === 'EASY'
                      ? 'border-emerald-700 bg-emerald-50 ring-1 ring-emerald-700/30'
                      : 'border-stone-200 bg-stone-50 hover:bg-stone-100'
                  }`}
                >
                  <input
                    type="radio"
                    name="difficulty"
                    value="EASY"
                    checked={difficulty === 'EASY'}
                    onChange={() => setDifficulty('EASY')}
                    className="mt-0.5 accent-emerald-800"
                  />
                  <span>
                    <span className="block text-sm font-bold text-stone-900">Fácil</span>
                    <span className="block text-xs text-stone-600">
                      Escolhe um atributo aleatório na vez do computador.
                    </span>
                  </span>
                </label>
              </div>
            </fieldset>

            <div className="flex flex-wrap items-center gap-3 pt-2">
              <button
                type="submit"
                disabled={isCreating}
                className="w-full cursor-pointer rounded-xl bg-emerald-800 px-6 py-3 text-sm font-bold text-white shadow-sm transition hover:bg-emerald-900 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-emerald-900 disabled:cursor-not-allowed disabled:opacity-60 sm:w-auto"
              >
                {isCreating ? 'Embaralhando cartas...' : 'Nova partida'}
              </button>

              <Link
                to="/gallery"
                className="w-full rounded-xl border border-stone-300 bg-stone-50 px-5 py-3 text-center text-sm font-semibold text-stone-800 transition hover:bg-stone-100 sm:w-auto"
              >
                Ver galeria das 32 cartas
              </Link>
            </div>
          </form>
        </section>

        {/* Regras rápidas */}
        <aside className="rounded-2xl border border-stone-200 bg-white p-6 shadow-sm lg:col-span-2">
          <h2 className="text-lg font-bold text-stone-900">Como jogar</h2>
          <ul className="mt-3 space-y-2.5 text-sm text-stone-700">
            <li className="flex gap-2">
              <span className="font-bold text-emerald-800">1.</span>
              <span>
                Cada lado começa com <strong>16 cartas</strong> embaralhadas.
              </span>
            </li>
            <li className="flex gap-2">
              <span className="font-bold text-emerald-800">2.</span>
              <span>
                Na sua vez, escolha um dos 5 atributos. Em{' '}
                <strong>Filhotes por ninhada/postura</strong>, o{' '}
                <strong className="text-amber-900">menor valor vence</strong> (espécies que
                geram menos filhotes se recuperam mais devagar).
              </span>
            </li>
            <li className="flex gap-2">
              <span className="font-bold text-emerald-800">3.</span>
              <span>
                <strong>Super Trunfo (D1 — Ararinha-azul)</strong> vence qualquer carta,
                exceto as do <strong>Grupo A</strong> (Mamíferos Terrestres), que a derrotam.
              </span>
            </li>
            <li className="flex gap-2">
              <span className="font-bold text-emerald-800">4.</span>
              <span>
                Em <strong>empate</strong>, as cartas acumulam no monte de empate para o
                próximo vencedor levar todas.
              </span>
            </li>
          </ul>
        </aside>
      </div>
    </div>
  );
}
