import { Link, NavLink, Route, Routes } from 'react-router-dom';
import { CreditsPage } from './pages/CreditsPage';
import { GalleryPage } from './pages/GalleryPage';
import { GamePage } from './pages/GamePage';
import { HomePage } from './pages/HomePage';

export function App() {
  return (
    <div className="flex min-h-screen flex-col">
      <a
        href="#main-content"
        className="sr-only focus:not-sr-only focus:fixed focus:top-2 focus:left-2 focus:z-50 focus:rounded-lg focus:bg-amber-300 focus:px-3 focus:py-2 focus:text-sm focus:font-bold focus:text-amber-950"
      >
        Pular para o conteúdo principal
      </a>

      <header className="border-b border-emerald-950/10 bg-emerald-950 text-stone-100">
        <div className="mx-auto flex max-w-5xl flex-wrap items-center justify-between gap-2 px-3 py-3 sm:px-6">
          <Link
            to="/"
            className="flex items-center gap-2 text-sm font-extrabold tracking-tight text-white hover:text-emerald-200 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-emerald-300 sm:text-base"
          >
            <span
              aria-hidden="true"
              className="flex h-8 w-8 shrink-0 items-center justify-center rounded-lg bg-emerald-700 text-emerald-100"
            >
              <svg
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                strokeWidth="2.2"
                className="h-5 w-5"
              >
                <path d="M12 3c4.5 2 7 6 7 11a7 7 0 0 1-14 0c0-5 2.5-9 7-11Z" />
                <path d="M12 7v12" />
              </svg>
            </span>
            <span>Eco Super Trunfo</span>
          </Link>

          <nav aria-label="Navegação principal" className="flex items-center gap-1 sm:gap-2">
            <NavLink
              to="/"
              end
              className={({ isActive }) =>
                `rounded-lg px-2.5 py-1.5 text-xs font-semibold transition focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-emerald-300 sm:px-3 sm:text-sm ${
                  isActive
                    ? 'bg-emerald-800 text-white'
                    : 'text-emerald-100 hover:bg-emerald-900 hover:text-white'
                }`
              }
            >
              Início
            </NavLink>
            <NavLink
              to="/gallery"
              className={({ isActive }) =>
                `rounded-lg px-2.5 py-1.5 text-xs font-semibold transition focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-emerald-300 sm:px-3 sm:text-sm ${
                  isActive
                    ? 'bg-emerald-800 text-white'
                    : 'text-emerald-100 hover:bg-emerald-900 hover:text-white'
                }`
              }
            >
              Galeria
            </NavLink>
            <NavLink
              to="/credits"
              className={({ isActive }) =>
                `rounded-lg px-2.5 py-1.5 text-xs font-semibold transition focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-emerald-300 sm:px-3 sm:text-sm ${
                  isActive
                    ? 'bg-emerald-800 text-white'
                    : 'text-emerald-100 hover:bg-emerald-900 hover:text-white'
                }`
              }
            >
              Créditos
            </NavLink>
          </nav>
        </div>
      </header>

      <main
        id="main-content"
        className="mx-auto w-full max-w-5xl flex-1 px-3 py-5 sm:px-6 sm:py-8"
      >
        <Routes>
          <Route path="/" element={<HomePage />} />
          <Route path="/games/:gameId" element={<GamePage />} />
          <Route path="/gallery" element={<GalleryPage />} />
          <Route path="/credits" element={<CreditsPage />} />
          <Route
            path="*"
            element={
              <div className="rounded-2xl border border-stone-200 bg-white p-8 text-center">
                <h1 className="text-xl font-bold text-stone-900">Página não encontrada</h1>
                <p className="mt-2 text-sm text-stone-600">
                  O endereço acessado não existe no Eco Super Trunfo.
                </p>
                <Link
                  to="/"
                  className="mt-4 inline-block rounded-xl bg-emerald-800 px-5 py-2.5 text-sm font-bold text-white hover:bg-emerald-900"
                >
                  Voltar ao início
                </Link>
              </div>
            }
          />
        </Routes>
      </main>

      <footer className="border-t border-stone-200 bg-white/70 px-4 py-4 text-center text-xs text-stone-600">
        Eco Super Trunfo • Dados baseados na Portaria MMA nº 148/2022 e bases científicas públicas.{' '}
        <Link
          to="/credits"
          className="font-semibold text-emerald-900 underline decoration-emerald-700/60 underline-offset-2 hover:text-emerald-950"
        >
          Ver créditos e licenças das imagens
        </Link>
      </footer>
    </div>
  );
}

export default App;
