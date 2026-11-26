package com.ecosupertrunfo.repository;

import com.ecosupertrunfo.domain.GameCardPile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GameCardPileRepository extends JpaRepository<GameCardPile, Long> {

    /**
     * Retorna todas as 32 cartas da partida ordenadas por position crescente
     * para reconstruir fielmente as filas PLAYER, CPU e TIE_PILE.
     */
    List<GameCardPile> findAllByGameIdOrderByPositionAsc(Long gameId);
}
