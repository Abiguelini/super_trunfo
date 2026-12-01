import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { ApiError, apiClient } from '../api/client';
import { GameTable } from '../components/GameTable';
import { GamePage } from '../pages/GamePage';
import {
  createMockGameState,
  createMockRoundResponse,
  mockCardAlbatroz,
} from './testFixtures';

describe('GameTable', () => {
  it('renderiza carta do jogador com 5 atributos clicáveis, selo "menor vence", placar e fallback visual', async () => {
    const user = userEvent.setup();
    const onChooseAttribute = vi.fn();
    const state = createMockGameState({
      roundCount: 2,
      maxRounds: 50,
      playerCardCount: 17,
      cpuCardCount: 13,
      tiePileSize: 2,
      playerTopCard: mockCardAlbatroz,
    });

    render(
      <GameTable
        gameState={state}
        isSubmitting={false}
        onChooseAttribute={onChooseAttribute}
        onPlayCpuTurn={vi.fn()}
      />,
    );

    expect(screen.getByText('Rodada 3 de 50')).toBeInTheDocument();
    expect(screen.getByText('Sua vez')).toBeInTheDocument();
    expect(screen.getByText('Albatroz-errante')).toBeInTheDocument();
    expect(screen.getByText('menor vence')).toBeInTheDocument();
    expect(screen.getByTestId('card-image-fallback-D6')).toHaveTextContent(
      'Diomedea exulans',
    );

    const weightButton = screen.getByRole('button', { name: /Escolher Peso médio/i });
    await user.click(weightButton);
    expect(onChooseAttribute).toHaveBeenCalledWith(1);
  });

  it('na vez do computador desabilita escolha de atributos e exibe botão "Ver jogada do computador"', async () => {
    const user = userEvent.setup();
    const onPlayCpuTurn = vi.fn();
    const state = createMockGameState({ currentTurn: 'CPU' });

    render(
      <GameTable
        gameState={state}
        isSubmitting={false}
        onChooseAttribute={vi.fn()}
        onPlayCpuTurn={onPlayCpuTurn}
      />,
    );

    expect(screen.queryByRole('button', { name: /Escolher Peso médio/i })).not.toBeInTheDocument();
    const cpuButton = screen.getByRole('button', { name: /Ver jogada do computador/i });
    await user.click(cpuButton);
    expect(onPlayCpuTurn).toHaveBeenCalledTimes(1);
  });
});

describe('GamePage (integração com API mockada)', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('envia expectedRoundNumber = roundCount + 1 na jogada do jogador e exibe resultado', async () => {
    const user = userEvent.setup();
    const initialState = createMockGameState({ gameId: 42, roundCount: 3 });
    const roundResponse = createMockRoundResponse({
      roundNumber: 4,
      gameState: createMockGameState({ gameId: 42, roundCount: 4, playerCardCount: 17, cpuCardCount: 15 }),
    });

    vi.spyOn(apiClient, 'getGameState').mockResolvedValueOnce(initialState);
    const playSpy = vi.spyOn(apiClient, 'playRound').mockResolvedValueOnce(roundResponse);

    render(
      <MemoryRouter initialEntries={['/games/42']}>
        <Routes>
          <Route path="/games/:gameId" element={<GamePage />} />
        </Routes>
      </MemoryRouter>,
    );

    const weightButton = await screen.findByRole('button', { name: /Escolher Peso médio/i });
    await user.click(weightButton);

    expect(playSpy).toHaveBeenCalledWith(42, {
      attributeId: 1,
      expectedRoundNumber: 4,
    });
    expect(await screen.findByText('Você venceu a rodada!')).toBeInTheDocument();
  });

  it('envia POST sem attributeId na vez do computador', async () => {
    const user = userEvent.setup();
    const cpuTurnState = createMockGameState({
      gameId: 42,
      roundCount: 1,
      currentTurn: 'CPU',
    });
    const roundResponse = createMockRoundResponse({
      roundNumber: 2,
      turnOwner: 'CPU',
      result: 'CPU_WIN',
    });

    vi.spyOn(apiClient, 'getGameState').mockResolvedValueOnce(cpuTurnState);
    const playSpy = vi.spyOn(apiClient, 'playRound').mockResolvedValueOnce(roundResponse);

    render(
      <MemoryRouter initialEntries={['/games/42']}>
        <Routes>
          <Route path="/games/:gameId" element={<GamePage />} />
        </Routes>
      </MemoryRouter>,
    );

    const cpuButton = await screen.findByRole('button', {
      name: /Ver jogada do computador/i,
    });
    await user.click(cpuButton);

    expect(playSpy).toHaveBeenCalledWith(42, {
      expectedRoundNumber: 2,
    });
  });

  it('ao receber 409 Conflict, avisa o usuário e recarrega o estado via GET', async () => {
    const user = userEvent.setup();
    const staleState = createMockGameState({ gameId: 42, roundCount: 1 });
    const syncedState = createMockGameState({
      gameId: 42,
      roundCount: 2,
      currentTurn: 'CPU',
    });

    const getSpy = vi
      .spyOn(apiClient, 'getGameState')
      .mockResolvedValueOnce(staleState)
      .mockResolvedValueOnce(syncedState);
    vi.spyOn(apiClient, 'playRound').mockRejectedValueOnce(
      new ApiError('Rodada esperada divergente.', 409, {
        status: 409,
        title: 'Conflito de estado da partida',
        detail: 'Rodada esperada divergente.',
      }),
    );

    render(
      <MemoryRouter initialEntries={['/games/42']}>
        <Routes>
          <Route path="/games/:gameId" element={<GamePage />} />
        </Routes>
      </MemoryRouter>,
    );

    const weightButton = await screen.findByRole('button', { name: /Escolher Peso médio/i });
    await user.click(weightButton);

    expect(await screen.findByText(/Estado sincronizado \(conflito 409\)/i)).toBeInTheDocument();
    await waitFor(() => {
      expect(getSpy).toHaveBeenCalledTimes(2);
    });
    expect(screen.getByRole('button', { name: /Ver jogada do computador/i })).toBeInTheDocument();
  });
});
