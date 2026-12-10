import { useEffect, useRef, useState } from 'react';
import type { CardResponse } from '../api/types';
import { getImageCredit } from '../data/imageCredits';
import { formatAttributeValue } from '../utils/formatAttributeValue';
import { getGroupTheme } from '../utils/groupTheme';
import { GroupIcon } from './GroupIcon';
import { SourceLinks } from './SourceLinks';

interface CardViewProps {
  card: CardResponse;
  /** Quando true, os 5 atributos viram botões clicáveis para o jogador escolher sua jogada. */
  interactive?: boolean;
  /** Desabilita botões enquanto uma requisição está em andamento. */
  disabled?: boolean;
  /** ID do atributo selecionado/comparado na rodada para destaque visual. */
  highlightedAttributeId?: number | null;
  /** Callback ao clicar em um atributo (apenas quando interactive = true). */
  onSelectAttribute?: (attributeId: number) => void;
  /** Rótulo de contexto no topo (ex.: "Sua carta" ou "Carta do computador"). */
  ownerLabel?: string;
  /** Exibe as fontes de cada atributo (útil no detalhe da Galeria). */
  showAttributeSources?: boolean;
  /** Enquadramento da foto: 'contain' (padrão, mostra o animal inteiro) ou 'cover' (usa credit.focus). */
  imageFit?: 'contain' | 'cover';
}

/**
 * Componente visual da carta do Eco Super Trunfo.
 * Usa container aspect-[4/3] com object-contain sobre o fundo do grupo para exibir
 * o animal inteiro sem cortes (suportando object-cover com ponto de foco opcional por carta),
 * além de fallback visual por grupo quando não há foto livre disponível.
 */
export function CardView({
  card,
  interactive = false,
  disabled = false,
  highlightedAttributeId = null,
  onSelectAttribute,
  ownerLabel,
  showAttributeSources = false,
  imageFit = 'contain',
}: CardViewProps) {
  const theme = getGroupTheme(card.group);
  const imageCredit = getImageCredit(card.code);
  const hasRegisteredImage = imageCredit ? imageCredit.hasImage : Boolean(card.imageUrl);
  const shouldLoadImage = Boolean(card.imageUrl) && hasRegisteredImage;
  const imageKey = shouldLoadImage ? `${card.code}:${card.imageUrl}` : '';
  const imageAltPrefix = imageCredit?.mediaType === 'illustration' ? 'Ilustração' : 'Fotografia';

  const imgRef = useRef<HTMLImageElement | null>(null);
  const [trackedImageKey, setTrackedImageKey] = useState(imageKey);
  const [imageStatus, setImageStatus] = useState<'loading' | 'loaded' | 'error'>(
    shouldLoadImage ? 'loading' : 'error',
  );

  // Reseta o estado de carregamento/erro somente quando a carta ou imageUrl muda de fato
  // (evita que um useEffect pós-montagem sobrescreva onLoad de imagens já em cache).
  if (trackedImageKey !== imageKey) {
    setTrackedImageKey(imageKey);
    setImageStatus(shouldLoadImage ? 'loading' : 'error');
  }

  // Se a imagem já estava no cache do navegador (complete + naturalWidth > 0), marca como carregada
  useEffect(() => {
    if (!shouldLoadImage) {
      return;
    }
    const img = imgRef.current;
    if (img && img.complete && img.naturalWidth > 0) {
      setImageStatus('loaded');
    }
  }, [imageKey, shouldLoadImage]);

  const imageLoaded = imageStatus === 'loaded';
  const imageFailed = imageStatus === 'error';

  const orderedAttributes = [...card.attributes].sort(
    (a, b) => a.displayOrder - b.displayOrder,
  );

  return (
    <article
      className={`overflow-hidden rounded-2xl border-2 bg-white shadow-md ${
        card.superTrump ? 'border-amber-500 ring-2 ring-amber-300/70' : theme.borderColor
      }`}
      aria-label={`Carta ${card.code} — ${card.name}`}
    >
      {/* Cabeçalho da carta */}
      <div className={`${theme.headerBg} px-4 py-3 text-white`}>
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div className="flex items-center gap-2">
            <span className="inline-flex items-center gap-1.5 rounded-lg bg-white/15 px-2.5 py-1 text-sm font-bold tracking-wide">
              <GroupIcon group={card.group} className="h-4 w-4" />
              {card.code}
            </span>
            <span className="text-xs font-medium text-white/90">
              {card.category}
            </span>
          </div>

          <div className="flex items-center gap-1.5">
            {ownerLabel && (
              <span className="rounded-full bg-black/25 px-2.5 py-0.5 text-xs font-semibold text-white">
                {ownerLabel}
              </span>
            )}
            {card.superTrump && (
              <span className="rounded-full bg-amber-300 px-2.5 py-0.5 text-xs font-extrabold tracking-wide text-amber-950 uppercase">
                Super Trunfo
              </span>
            )}
          </div>
        </div>

        <h2 className="mt-2 text-lg leading-tight font-bold">{card.name}</h2>
        <p className="text-xs italic text-white/85">{card.scientificName}</p>
      </div>

      {/* Área da foto (aspect 4:3) com object-contain sobre fundo do grupo ou object-cover com ponto de foco */}
      <div
        className={`relative aspect-[4/3] w-full overflow-hidden border-b border-stone-200 bg-gradient-to-br ${theme.fallbackBg}`}
      >
        {!imageLoaded && (
          <div
            data-testid={`card-image-fallback-${card.code}`}
            className={`flex h-full w-full flex-col items-center justify-center px-4 text-center ${theme.fallbackText}`}
          >
            <div className="flex h-12 w-12 items-center justify-center rounded-full bg-white/85 shadow-sm">
              <GroupIcon group={card.group} className="h-7 w-7" />
            </div>
            <p className="mt-2 text-xs font-bold tracking-wider uppercase opacity-80">
              {card.code} • {theme.label}
            </p>
            <p className="text-sm font-medium italic">{card.scientificName}</p>
            {!hasRegisteredImage && (
              <p className="mt-2 rounded-full bg-white/80 px-3 py-0.5 text-xs font-semibold">
                Foto livre indisponível
              </p>
            )}
          </div>
        )}

        {shouldLoadImage && !imageFailed && (
          <img
            ref={imgRef}
            src={card.imageUrl}
            alt={`${imageAltPrefix} de ${card.name} (${card.scientificName})`}
            style={
              imageFit === 'cover'
                ? { objectPosition: imageCredit?.focus ?? '50% 50%' }
                : undefined
            }
            onLoad={() => setImageStatus('loaded')}
            onError={() => setImageStatus('error')}
            className={`absolute inset-0 h-full w-full transition-opacity duration-200 motion-reduce:transition-none ${
              imageFit === 'cover' ? 'object-cover' : 'object-contain p-1.5'
            } ${imageLoaded ? 'opacity-100' : 'opacity-0'}`}
          />
        )}
      </div>

      {/* Lista dos 5 atributos */}
      <div className="space-y-2 p-3 sm:p-4">
        {interactive && (
          <p className="text-xs font-medium text-stone-600">
            Escolha um atributo para disputar a rodada:
          </p>
        )}

        <ul className="space-y-1.5" aria-label={`Atributos de ${card.name}`}>
          {orderedAttributes.map((attr) => {
            const formattedValue = formatAttributeValue(attr.value, attr.code, attr.unit);
            const isHighlighted = highlightedAttributeId === attr.attributeId;
            const rowClasses = isHighlighted
              ? 'border-emerald-700 bg-emerald-100/90 text-emerald-950 ring-2 ring-emerald-500/40'
              : 'border-stone-200 bg-stone-50 text-stone-900';

            if (interactive && onSelectAttribute) {
              return (
                <li key={attr.attributeId}>
                  <button
                    type="button"
                    disabled={disabled}
                    onClick={() => onSelectAttribute(attr.attributeId)}
                    aria-label={`Escolher ${attr.name}: ${formattedValue}${
                      !attr.higherWins ? ' (menor vence)' : ''
                    }`}
                    className={`flex w-full items-center justify-between gap-2 rounded-xl border px-3 py-2.5 text-left transition ${rowClasses} ${
                      disabled
                        ? 'cursor-not-allowed opacity-60'
                        : `cursor-pointer hover:border-emerald-700 hover:bg-emerald-50 focus-visible:outline-none focus-visible:ring-2 ${theme.accentRing}`
                    }`}
                  >
                    <div className="min-w-0">
                      <div className="flex flex-wrap items-center gap-1.5">
                        <span className="text-sm font-semibold">{attr.name}</span>
                        {!attr.higherWins && (
                          <span className="rounded-full bg-amber-200 px-2 py-0.5 text-[11px] font-bold text-amber-950">
                            menor vence
                          </span>
                        )}
                      </div>
                    </div>
                    <span className="shrink-0 text-right text-sm font-bold text-emerald-950">
                      {formattedValue}
                    </span>
                  </button>
                </li>
              );
            }

            return (
              <li
                key={attr.attributeId}
                className={`rounded-xl border px-3 py-2 ${rowClasses}`}
              >
                <div className="flex items-center justify-between gap-2">
                  <div className="flex flex-wrap items-center gap-1.5">
                    <span className="text-sm font-semibold">{attr.name}</span>
                    {!attr.higherWins && (
                      <span className="rounded-full bg-amber-200 px-2 py-0.5 text-[11px] font-bold text-amber-950">
                        menor vence
                      </span>
                    )}
                  </div>
                  <span className="shrink-0 text-right text-sm font-bold">
                    {formattedValue}
                  </span>
                </div>
                {showAttributeSources && attr.source && (
                  <p className="mt-1 text-xs text-stone-600">
                    Fonte: <SourceLinks source={attr.source} />
                  </p>
                )}
              </li>
            );
          })}
        </ul>
      </div>
    </article>
  );
}
