import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { describe, expect, it, vi } from 'vitest';
import { GameFinished } from '../components/GameFinished';
import { createMockGameState, createMockHistory } from './testFixtures';

describe('GameFinished', () => {
  it('exibe vitória do jogador, motivo CARDS_DEPLETED traduzido, estatísticas e botão "Jogar de novo"', async () => {
    const user = userEvent.setup();
    const onPlayAgain = vi.fn();
    const state = createMockGameState({
      status: 'FINISHED',
      winner: 'PLAYER',
      finishReason: 'CARDS_DEPLETED',
      playerCardCount: 32,
      cpuCardCount: 0,
      roundCount: 18,
    });
    const history = createMockHistory();

    render(
      <MemoryRouter>
        <GameFinished
          gameState={state}
          history={history}
          historyLoading={false}
          historyError={null}
          isCreatingNewGame={false}
          onPlayAgain={onPlayAgain}
        />
      </MemoryRouter>,
    );

    expect(screen.getByText(/Parabéns! Você venceu a partida!/i)).toBeInTheDocument();
    expect(screen.getByText(/O computador ficou sem cartas na mão/i)).toBeInTheDocument();
    expect(screen.getByText('18 / 50')).toBeInTheDocument();
    expect(screen.getByText('11')).toBeInTheDocument();
    expect(screen.getByText('Albatroz-errante')).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: /Jogar de novo/i }));
    expect(onPlayAgain).toHaveBeenCalledTimes(1);
  });

  it('exibe empate final (winner null) e motivo MAX_ROUNDS_REACHED traduzido', () => {
    const state = createMockGameState({
      status: 'FINISHED',
      winner: null,
      finishReason: 'MAX_ROUNDS_REACHED',
      playerCardCount: 15,
      cpuCardCount: 15,
      tiePileSize: 2,
      roundCount: 50,
    });

    render(
      <MemoryRouter>
        <GameFinished
          gameState={state}
          history={null}
          historyLoading={false}
          historyError={null}
          isCreatingNewGame={false}
          onPlayAgain={vi.fn()}
        />
      </MemoryRouter>,
    );

    expect(screen.getByText('Empate final!')).toBeInTheDocument();
    expect(
      screen.getByText(/Limite máximo de rodadas atingido com a mesma quantidade de cartas/i),
    ).toBeInTheDocument();
  });

  it('traduz corretamente o motivo TIE_ON_LAST_CARD quando o jogador perde sem cartas para desempatar', () => {
    const state = createMockGameState({
      status: 'FINISHED',
      winner: 'CPU',
      finishReason: 'TIE_ON_LAST_CARD',
      playerCardCount: 0,
      cpuCardCount: 30,
      tiePileSize: 2,
    });

    render(
      <MemoryRouter>
        <GameFinished
          gameState={state}
          history={null}
          historyLoading={false}
          historyError={null}
          isCreatingNewGame={false}
          onPlayAgain={vi.fn()}
        />
      </MemoryRouter>,
    );

    expect(screen.getByText(/O computador venceu a partida/i)).toBeInTheDocument();
    expect(
      screen.getByText(/Empate na última carta: você ficou sem cartas para desempatar/i),
    ).toBeInTheDocument();
  });
});
