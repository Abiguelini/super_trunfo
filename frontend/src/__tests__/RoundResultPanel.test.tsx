import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it, vi } from 'vitest';
import { RoundResultPanel } from '../components/RoundResultPanel';
import { createMockRoundResponse, mockCardSuperTrump } from './testFixtures';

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
});
