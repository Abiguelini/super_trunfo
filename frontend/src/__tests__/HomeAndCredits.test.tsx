import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { apiClient } from '../api/client';
import { CardView } from '../components/CardView';
import { CreditsPage } from '../pages/CreditsPage';
import { GalleryPage } from '../pages/GalleryPage';
import { HomePage } from '../pages/HomePage';
import { createMockGameState, mockCardAlbatroz, mockCardMico } from './testFixtures';

describe('HomePage (dificuldade EASY/NORMAL)', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('envia difficulty=EASY ao selecionar Fácil e iniciar nova partida', async () => {
    const user = userEvent.setup();
    vi.spyOn(apiClient, 'listDecks').mockResolvedValueOnce([
      {
        id: 1,
        code: 'brazil-endangered-fauna',
        name: 'Animais Ameaçados do Brasil',
        description: '32 espécies ameaçadas.',
        superTrumpDefeatedByGroup: 'A',
        cardCount: 32,
      },
    ]);
    const createSpy = vi.spyOn(apiClient, 'createGame').mockResolvedValueOnce(
      createMockGameState({ gameId: 77, difficulty: 'EASY' }),
    );

    render(
      <MemoryRouter initialEntries={['/']}>
        <Routes>
          <Route path="/" element={<HomePage />} />
          <Route path="/games/:gameId" element={<div>Partida carregada</div>} />
        </Routes>
      </MemoryRouter>,
    );

    const easyRadio = await screen.findByRole('radio', { name: /Fácil/i });
    await user.click(easyRadio);
    await user.click(screen.getByRole('button', { name: /Nova partida/i }));

    expect(createSpy).toHaveBeenCalledWith({
      deckId: 1,
      difficulty: 'EASY',
      maxRounds: 50,
    });
    expect(await screen.findByText('Partida carregada')).toBeInTheDocument();
  });
});

describe('GalleryPage e CreditsPage (créditos de imagem)', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('exibe autor, licença e link do Wikimedia Commons no detalhe da carta na Galeria', async () => {
    const user = userEvent.setup();
    vi.spyOn(apiClient, 'listDeckCards').mockResolvedValueOnce([mockCardAlbatroz]);

    render(
      <MemoryRouter>
        <GalleryPage />
      </MemoryRouter>,
    );

    const cardButton = await screen.findByRole('button', { name: /Albatroz-errante/i });
    await user.click(cardButton);

    expect(await screen.findByText('Crédito da imagem')).toBeInTheDocument();
    expect(screen.getByText('JJ Harrison')).toBeInTheDocument();
    expect(screen.getByText(/imagem redimensionada/i)).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /CC BY-SA 3\.0/i })).toBeInTheDocument();
    const commonsLink = screen.getByRole('link', { name: /Wikimedia Commons/i });
    expect(commonsLink).toHaveAttribute('target', '_blank');
    expect(commonsLink).toHaveAttribute('rel', 'noopener noreferrer');
  });

  it('exibe crédito de ilustração gerada por IA no detalhe da carta C8 na Galeria', async () => {
    const user = userEvent.setup();
    const c8Card = {
      ...mockCardAlbatroz,
      id: 24,
      code: 'C8',
      group: 'C',
      name: 'Jararacuçu-tapete',
      scientificName: 'Bothrops pirajai',
      category: 'Répteis e Peixes',
      imageUrl: '/images/cards/c8-jararacucu-tapete.jpeg',
    };
    vi.spyOn(apiClient, 'listDeckCards').mockResolvedValueOnce([c8Card]);

    render(
      <MemoryRouter>
        <GalleryPage />
      </MemoryRouter>,
    );

    const cardButton = await screen.findByRole('button', { name: /Jararacuçu-tapete/i });
    await user.click(cardButton);

    expect(await screen.findByText('Crédito da imagem')).toBeInTheDocument();
    expect(screen.getByText('Ilustração')).toBeInTheDocument();
    expect(screen.getByText('Álvaro (com Gemini)')).toBeInTheDocument();
    expect(screen.getByText('Uso educacional no projeto Eco Super Trunfo')).toBeInTheDocument();
    expect(
      screen.getByText(/ilustração gerada por IA, ilustrativa da espécie, não é uma fotografia/i),
    ).toBeInTheDocument();
    expect(
      screen.getByText(/outras 31 cartas utilizam fotografias com licença livre do Wikimedia Commons/i),
    ).toBeInTheDocument();
  });

  it('exibe todas as 32 entradas na página de Créditos distinguindo 31 fotos e a ilustração da C8', () => {
    render(
      <MemoryRouter>
        <CreditsPage />
      </MemoryRouter>,
    );

    expect(screen.getByText('Créditos e Licenças')).toBeInTheDocument();
    expect(screen.getAllByText('Foto (redimensionada)').length).toBe(31);
    expect(screen.getAllByText('Ilustração').length).toBe(1);
    expect(screen.getByText('Onça-pintada')).toBeInTheDocument();
    expect(screen.getByText('Jararacuçu-tapete')).toBeInTheDocument();
    expect(screen.getByText('Álvaro (com Gemini)')).toBeInTheDocument();
    expect(screen.getByText('Uso educacional no projeto Eco Super Trunfo')).toBeInTheDocument();
    expect(
      screen.getByText(/ilustração gerada por IA, ilustrativa da espécie, não é uma fotografia/i),
    ).toBeInTheDocument();
  });
});

describe('CardView (enquadramento, ponto de foco, ilustração C8 e fallback)', () => {
  it('usa object-contain por padrão para mostrar a foto inteira e aplica focus em object-cover', () => {
    const { rerender } = render(<CardView card={mockCardMico} />);
    const imgContain = screen.getByRole('img', { name: /Mico-leão-dourado/i });
    expect(imgContain.className).toContain('object-contain');

    rerender(<CardView card={mockCardMico} imageFit="cover" />);
    const imgCover = screen.getByRole('img', { name: /Mico-leão-dourado/i });
    expect(imgCover.className).toContain('object-cover');
    expect(imgCover).toHaveStyle({ objectPosition: '50% 22%' });
  });

  it('renderiza a ilustração da carta C8 com alt indicando Ilustração', () => {
    const c8Card = {
      ...mockCardAlbatroz,
      id: 24,
      code: 'C8',
      group: 'C',
      name: 'Jararacuçu-tapete',
      scientificName: 'Bothrops pirajai',
      category: 'Répteis e Peixes',
      imageUrl: '/images/cards/c8-jararacucu-tapete.jpeg',
    };

    render(<CardView card={c8Card} />);

    const img = screen.getByRole('img', { name: /Ilustração de Jararacuçu-tapete/i });
    expect(img).toHaveAttribute('src', '/images/cards/c8-jararacucu-tapete.jpeg');
  });

  it('mostra "Foto livre indisponível" no fallback quando uma carta não possui imagem', () => {
    const cardWithoutImage = {
      ...mockCardAlbatroz,
      id: 99,
      code: 'Z9',
      group: 'C',
      name: 'Espécie sem imagem',
      scientificName: 'Species exemplum',
      imageUrl: '',
    };

    render(<CardView card={cardWithoutImage} />);

    expect(screen.getByText('Foto livre indisponível')).toBeInTheDocument();
    expect(screen.queryByRole('img')).not.toBeInTheDocument();
  });
});
