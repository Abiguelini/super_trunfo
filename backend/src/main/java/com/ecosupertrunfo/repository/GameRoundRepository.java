package com.ecosupertrunfo.repository;

import com.ecosupertrunfo.domain.GameRound;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface GameRoundRepository extends JpaRepository<GameRound, Long> {

    @Query("""
            SELECT gr
            FROM GameRound gr
            JOIN FETCH gr.playerCard
            JOIN FETCH gr.cpuCard
            JOIN FETCH gr.chosenAttribute
            WHERE gr.game.id = :gameId
            ORDER BY gr.roundNumber ASC
            """)
    List<GameRound> findAllByGameIdWithDetailsOrderByRoundNumberAsc(@Param("gameId") Long gameId);
}
