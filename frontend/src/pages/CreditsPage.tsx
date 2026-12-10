import { Link } from 'react-router-dom';
import { GroupIcon } from '../components/GroupIcon';
import { IMAGE_CREDITS } from '../data/imageCredits';
import { getGroupTheme } from '../utils/groupTheme';

export function CreditsPage() {
  const photosCount = IMAGE_CREDITS.filter(
    (item) => item.hasImage && item.mediaType === 'photo',
  ).length;
  const illustrationsCount = IMAGE_CREDITS.filter(
    (item) => item.hasImage && item.mediaType === 'illustration',
  ).length;

  return (
    <div className="space-y-6">
      <header className="space-y-2">
        <h1 className="text-2xl font-extrabold text-stone-900 sm:text-3xl">
          Créditos e Licenças
        </h1>
        <p className="max-w-3xl text-sm leading-relaxed text-stone-700">
          O <strong>Eco Super Trunfo</strong> utiliza dados científicos públicos (Portaria MMA nº
          148/2022, ICMBio/SALVE, IUCN, Animal Diversity Web, AnAge e WikiAves). Das 32 cartas,{' '}
          <strong>{photosCount} utilizam fotografias com licença livre do Wikimedia Commons</strong>{' '}
          (Domínio Público, CC0, CC BY ou CC BY-SA), todas <strong>redimensionadas</strong> a partir
          dos arquivos originais para otimização web, sem outras alterações de conteúdo. A carta{' '}
          <strong>C8 (Jararacuçu-tapete, <em>Bothrops pirajai</em>)</strong> utiliza{' '}
          <strong>{illustrationsCount} ilustração gerada por IA</strong> (Gemini / Google),
          ilustrativa da espécie — não é uma fotografia — por não haver foto da espécie sob licença
          livre no Wikimedia Commons nem no iNaturalist.
        </p>
      </header>

      <section
        aria-label="Créditos das imagens das 32 cartas"
        className="overflow-hidden rounded-2xl border border-stone-200 bg-white shadow-sm"
      >
        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-stone-200 text-left text-xs sm:text-sm">
            <thead className="bg-stone-50 text-stone-700">
              <tr>
                <th scope="col" className="px-3 py-3 font-semibold">Carta</th>
                <th scope="col" className="px-3 py-3 font-semibold">Espécie</th>
                <th scope="col" className="px-3 py-3 font-semibold">Tipo</th>
                <th scope="col" className="px-3 py-3 font-semibold">Autor</th>
                <th scope="col" className="px-3 py-3 font-semibold">Licença / Uso</th>
                <th scope="col" className="px-3 py-3 font-semibold">Origem / Nota</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-stone-100 bg-white">
              {IMAGE_CREDITS.map((credit) => {
                const theme = getGroupTheme(credit.group);
                const isIllustration = credit.mediaType === 'illustration';

                return (
                  <tr key={credit.code} className="align-top">
                    <td className="px-3 py-2.5 whitespace-nowrap">
                      <span
                        className={`inline-flex items-center gap-1 rounded-md px-2 py-0.5 text-xs font-bold ${theme.badgeBg} ${theme.badgeText}`}
                      >
                        <GroupIcon group={credit.group} className="h-3.5 w-3.5" />
                        {credit.code}
                      </span>
                    </td>
                    <td className="px-3 py-2.5">
                      <p className="font-semibold text-stone-900">{credit.name}</p>
                      <p className="text-xs italic text-stone-600">{credit.scientificName}</p>
                    </td>
                    <td className="px-3 py-2.5 whitespace-nowrap">
                      {isIllustration ? (
                        <span className="inline-block rounded-full bg-amber-100 px-2.5 py-0.5 text-xs font-semibold text-amber-950">
                          Ilustração
                        </span>
                      ) : (
                        <span className="inline-block rounded-full bg-stone-100 px-2.5 py-0.5 text-xs font-medium text-stone-800">
                          Foto (redimensionada)
                        </span>
                      )}
                    </td>
                    <td className="px-3 py-2.5 text-stone-800">
                      {credit.hasImage ? credit.author : 'Fallback visual'}
                    </td>
                    <td className="px-3 py-2.5">
                      {credit.hasImage && credit.license ? (
                        credit.licenseUrl ? (
                          <a
                            href={credit.licenseUrl}
                            target="_blank"
                            rel="noopener noreferrer"
                            className="inline-block rounded-full bg-emerald-50 px-2.5 py-0.5 text-xs font-semibold text-emerald-900 underline decoration-emerald-700/50 underline-offset-2 hover:bg-emerald-100"
                          >
                            {credit.license}
                            <span className="sr-only"> (abre em nova aba)</span>
                          </a>
                        ) : (
                          <span className="inline-block rounded-full bg-stone-100 px-2.5 py-0.5 text-xs font-semibold text-stone-800">
                            {credit.license}
                          </span>
                        )
                      ) : (
                        <span className="text-xs text-stone-500">Sem imagem externa</span>
                      )}
                    </td>
                    <td className="px-3 py-2.5">
                      {credit.hasImage && credit.sourceUrl ? (
                        <a
                          href={credit.sourceUrl}
                          target="_blank"
                          rel="noopener noreferrer"
                          className="font-medium text-emerald-900 underline decoration-emerald-700/60 underline-offset-2 hover:text-emerald-950 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-emerald-800"
                        >
                          Wikimedia Commons
                          <span className="sr-only">
                            {' '}
                            — {credit.name} (abre em nova aba)
                          </span>
                        </a>
                      ) : (
                        <span className="text-xs text-stone-700">
                          {credit.note ?? 'Fallback visual por grupo'}
                        </span>
                      )}
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </section>

      <div className="flex flex-wrap gap-3">
        <Link
          to="/gallery"
          className="rounded-xl bg-emerald-800 px-5 py-2.5 text-sm font-bold text-white transition hover:bg-emerald-900"
        >
          Voltar para a galeria
        </Link>
        <Link
          to="/"
          className="rounded-xl border border-stone-300 bg-white px-5 py-2.5 text-sm font-semibold text-stone-800 transition hover:bg-stone-50"
        >
          Ir para o início
        </Link>
      </div>
    </div>
  );
}
