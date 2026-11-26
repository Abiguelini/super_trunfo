package com.ecosupertrunfo.domain;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Mantém o estado em memória de uma partida em andamento (sem dependência de JPA/banco).
 *
 * Decisão didática:
 * Usamos Deque (ArrayDeque) para as mãos do jogador e do computador porque o Super Trunfo
 * funciona como uma fila (FIFO): a carta disputada sai do topo (pollFirst) e as cartas ganhas
 * entram no final da pilha (addLast).
 */
public class GameState {

    private final Deque<Card> playerCards;
    private final Deque<Card> cpuCards;
    private final List<Card> tiePile;
    private final Set<Long> validAttributeIds;
    private final String superTrumpDefeatedByGroup;
    private final int maxRounds;

    private TurnOwner currentTurn;
    private GameStatus status;
    private TurnOwner winner;
    private FinishReason finishReason;
    private int roundCount;

    public GameState(List<Card> playerCards,
                     List<Card> cpuCards,
                     List<Card> tiePile,
                     Set<Long> validAttributeIds,
                     String superTrumpDefeatedByGroup,
                     int maxRounds,
                     TurnOwner currentTurn,
                     GameStatus status,
                     TurnOwner winner,
                     int roundCount) {
        this(playerCards, cpuCards, tiePile, validAttributeIds, superTrumpDefeatedByGroup,
                maxRounds, currentTurn, status, winner, null, roundCount);
    }

    public GameState(List<Card> playerCards,
                     List<Card> cpuCards,
                     List<Card> tiePile,
                     Set<Long> validAttributeIds,
                     String superTrumpDefeatedByGroup,
                     int maxRounds,
                     TurnOwner currentTurn,
                     GameStatus status,
                     TurnOwner winner,
                     FinishReason finishReason,
                     int roundCount) {
        if (maxRounds < 1) {
            throw new IllegalArgumentException("maxRounds deve ser maior ou igual a 1.");
        }
        this.playerCards = new ArrayDeque<>(playerCards);
        this.cpuCards = new ArrayDeque<>(cpuCards);
        this.tiePile = new ArrayList<>(tiePile);
        this.validAttributeIds = Collections.unmodifiableSet(new LinkedHashSet<>(validAttributeIds));
        this.superTrumpDefeatedByGroup = superTrumpDefeatedByGroup;
        this.maxRounds = maxRounds;
        this.currentTurn = currentTurn;
        this.status = status;
        this.winner = winner;
        this.finishReason = finishReason;
        this.roundCount = roundCount;
    }

    public List<Card> getPlayerCards() {
        return List.copyOf(playerCards);
    }

    public List<Card> getCpuCards() {
        return List.copyOf(cpuCards);
    }

    public List<Card> getTiePile() {
        return List.copyOf(tiePile);
    }

    public int getPlayerCardCount() {
        return playerCards.size();
    }

    public int getCpuCardCount() {
        return cpuCards.size();
    }

    public int getTiePileSize() {
        return tiePile.size();
    }

    public Card peekPlayerCard() {
        return playerCards.peekFirst();
    }

    public Card peekCpuCard() {
        return cpuCards.peekFirst();
    }

    public Card drawPlayerCard() {
        return playerCards.pollFirst();
    }

    public Card drawCpuCard() {
        return cpuCards.pollFirst();
    }

    public void addCardsToPlayerBottom(List<Card> cards) {
        for (Card card : cards) {
            playerCards.addLast(card);
        }
    }

    public void addCardsToCpuBottom(List<Card> cards) {
        for (Card card : cards) {
            cpuCards.addLast(card);
        }
    }

    public void addToTiePile(Card firstCard, Card secondCard) {
        tiePile.add(firstCard);
        tiePile.add(secondCard);
    }

    public List<Card> drainTiePile() {
        List<Card> drained = new ArrayList<>(tiePile);
        tiePile.clear();
        return drained;
    }

    public boolean hasAttribute(Long attributeId) {
        return attributeId != null && validAttributeIds.contains(attributeId);
    }

    public Set<Long> getValidAttributeIds() {
        return validAttributeIds;
    }

    public String getSuperTrumpDefeatedByGroup() {
        return superTrumpDefeatedByGroup;
    }

    public int getMaxRounds() {
        return maxRounds;
    }

    public TurnOwner getCurrentTurn() {
        return currentTurn;
    }

    public void setCurrentTurn(TurnOwner currentTurn) {
        this.currentTurn = currentTurn;
    }

    public GameStatus getStatus() {
        return status;
    }

    public TurnOwner getWinner() {
        return winner;
    }

    public FinishReason getFinishReason() {
        return finishReason;
    }

    public void finish(TurnOwner winner, FinishReason finishReason) {
        this.status = GameStatus.FINISHED;
        this.winner = winner;
        this.finishReason = finishReason;
    }

    public int getRoundCount() {
        return roundCount;
    }

    public int incrementRoundCount() {
        this.roundCount++;
        return this.roundCount;
    }
}
