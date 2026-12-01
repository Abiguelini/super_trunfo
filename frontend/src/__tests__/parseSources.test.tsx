import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { SourceLinks } from '../components/SourceLinks';
import { parseSources } from '../utils/parseSources';

describe('parseSources', () => {
  it('separa uma fonte simples no formato "Nome - URL"', () => {
    const result = parseSources(
      'WikiAves - https://www.wikiaves.com.br/wiki/albatroz-gigante',
    );
    expect(result).toEqual([
      {
        label: 'WikiAves',
        url: 'https://www.wikiaves.com.br/wiki/albatroz-gigante',
      },
    ]);
  });

  it('separa múltiplas fontes divididas por " | "', () => {
    const result = parseSources(
      'Animal Diversity Web - https://animaldiversity.org/accounts/Chrysocyon_brachyurus/ | Portaria MMA 148/2022 - https://www.gov.br/icmbio/portaria-148-2022.pdf',
    );
    expect(result).toEqual([
      {
        label: 'Animal Diversity Web',
        url: 'https://animaldiversity.org/accounts/Chrysocyon_brachyurus/',
      },
      {
        label: 'Portaria MMA 148/2022',
        url: 'https://www.gov.br/icmbio/portaria-148-2022.pdf',
      },
    ]);
  });

  it('mantém apenas texto quando não houver URL na fonte', () => {
    const result = parseSources('Relatório técnico ICMBio 2022 (sem link público)');
    expect(result).toEqual([
      {
        label: 'Relatório técnico ICMBio 2022 (sem link público)',
        url: null,
      },
    ]);
  });

  it('trata combinação de fonte com URL e fonte sem URL, além de valores vazios', () => {
    expect(parseSources(null)).toEqual([]);
    expect(parseSources('   ')).toEqual([]);

    const mixed = parseSources(
      'ICMBio - https://www.gov.br/icmbio | Observação de campo sem link',
    );
    expect(mixed).toEqual([
      { label: 'ICMBio', url: 'https://www.gov.br/icmbio' },
      { label: 'Observação de campo sem link', url: null },
    ]);
  });

  it('ignora esquemas não HTTP (como javascript:) por segurança', () => {
    const result = parseSources('Fonte suspeita - javascript:alert(1)');
    expect(result).toEqual([
      { label: 'Fonte suspeita - javascript:alert(1)', url: null },
    ]);
  });
});

describe('SourceLinks', () => {
  it('renderiza links clicáveis seguros e texto puro quando não há URL', () => {
    render(
      <SourceLinks source="ADW - https://animaldiversity.org/ | Texto sem link" />,
    );

    const link = screen.getByRole('link', { name: /ADW/i });
    expect(link).toHaveAttribute('href', 'https://animaldiversity.org/');
    expect(link).toHaveAttribute('target', '_blank');
    expect(link).toHaveAttribute('rel', 'noopener noreferrer');

    expect(screen.getByText('Texto sem link')).toBeInTheDocument();
    expect(screen.queryByRole('link', { name: /Texto sem link/i })).not.toBeInTheDocument();
  });
});
