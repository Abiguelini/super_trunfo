import { fireEvent, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';
import { CardView } from '../components/CardView';
import { RoundResultPanel } from '../components/RoundResultPanel';
import {
  createMockRoundResponse,
  mockCardAlbatroz,
  mockCardMico,
  mockCardSuperTrump,
} from './testFixtures';

describe('RoundResultPanel', () => {
  it('exibe vitória com valores formatados, carta do CPU revelada e "Você sabia?" com link clicável', async () => {
    const user = userEvent.setup();
    const onContinue = vi.fn();
    const round = createMockRoundResponse();

    render(<RoundResultPanel round={round} onContinue={onContinue} />);

    expect(screen.getByText('Você venceu a rodada!')).toBeInTheDocument();
    expect(screen.getByText('Mico-leão-dourado')).toBeInTheDocument();
    expect(screen.getAllByText('10 kg').length).toBeGreaterThanOrEqual(1);
    expect(screen.getAllByText('600 g').length).toBeGreaterThanOrEqual(1);
    expect(screen.getByText(/Você sabia\?/i)).toBeInTheDocument();

    const sourceLink = screen.getByRole('link', { name: /WikiAves/i });
    expect(sourceLink).toHaveAttribute(
      'href',
      'https://www.wikiaves.com.br/wiki/albatroz-gigante',
    );
    expect(sourceLink).toHaveAttribute('target', '_blank');
    expect(sourceLink).toHaveAttribute('rel', 'noopener noreferrer');

    await user.click(screen.getByRole('button', { name: /Próxima rodada/i }));
    expect(onContinue).toHaveBeenCalledTimes(1);
  });

  it('em empate (winnerFunFact nulo) exibe mensagem de empate e monte acumulado sem "Você sabia?"', () => {
    const drawRound = createMockRoundResponse({
      result: 'DRAW',
      playerValue: 2,
      cpuValue: 2,
      winnerFunFact: null,
      winnerFunFactSource: null,
      tiePileSizeAfter: 4,
    });

    render(<RoundResultPanel round={drawRound} onContinue={vi.fn()} />);

    expect(screen.getByText('Empate na rodada!')).toBeInTheDocument();
    expect(screen.getByText(/4 cartas acumuladas/i)).toBeInTheDocument();
    expect(screen.queryByText(/Você sabia\?/i)).not.toBeInTheDocument();
  });

  it('indica claramente quando a rodada foi decidida pelo Super Trunfo', () => {
    const superTrumpRound = createMockRoundResponse({
      playerCard: mockCardSuperTrump,
      decidedBySuperTrump: true,
      result: 'CPU_WIN',
    });

    render(<RoundResultPanel round={superTrumpRound} onContinue={vi.fn()} />);

    expect(screen.getByText(/Decidido pelo Super Trunfo/i)).toBeInTheDocument();
  });

  it('regressão: exibe a <img> da playerCard no painel de resultado mesmo quando já está em cache', () => {
    const c2Card = {
      ...mockCardAlbatroz,
      id: 18,
      code: 'C2',
      group: 'C',
      name: 'Tartaruga-de-couro',
      scientificName: 'Dermochelys coriacea',
      category: 'Répteis e Peixes',
      imageUrl: '/images/cards/c2-tartaruga-de-couro.jpg',
    };
    const round = createMockRoundResponse({ playerCard: c2Card });

    // Simula imagem já presente no cache do navegador (complete=true e naturalWidth>0 na montagem)
    const completeSpy = vi.spyOn(HTMLImageElement.prototype, 'complete', 'get').mockReturnValue(true);
    const widthSpy = vi.spyOn(HTMLImageElement.prototype, 'naturalWidth', 'get').mockReturnValue(640);

    try {
      render(<RoundResultPanel round={round} onContinue={vi.fn()} />);

      const playerImg = screen.getByRole('img', { name: /Tartaruga-de-couro/i });
      expect(playerImg).toHaveAttribute('src', '/images/cards/c2-tartaruga-de-couro.jpg');
      expect(playerImg.className).toContain('opacity-100');
      expect(screen.queryByTestId('card-image-fallback-C2')).not.toBeInTheDocument();
    } finally {
      completeSpy.mockRestore();
      widthSpy.mockRestore();
    }
  });

  it('regressão: reseta o estado de erro da imagem quando a carta do CardView muda', () => {
    const { rerender } = render(<CardView card={mockCardAlbatroz} />);

    const firstImg = screen.getByRole('img', { name: /Albatroz-errante/i });
    fireEvent.error(firstImg);

    // Após erro, a <img> é removida e o fallback permanece visível
    expect(screen.queryByRole('img', { name: /Albatroz-errante/i })).not.toBeInTheDocument();
    expect(screen.getByTestId('card-image-fallback-D6')).toBeInTheDocument();

    // Ao trocar a carta na mesma instância do componente, o erro é resetado e a nova <img> aparece
    rerender(<CardView card={mockCardMico} />);

    const secondImg = screen.getByRole('img', { name: /Mico-leão-dourado/i });
    expect(secondImg).toHaveAttribute('src', '/images/cards/a3-mico-leao-dourado.svg');

    fireEvent.load(secondImg);
    expect(secondImg.className).toContain('opacity-100');
    expect(screen.queryByTestId('card-image-fallback-A3')).not.toBeInTheDocument();
  });
});
