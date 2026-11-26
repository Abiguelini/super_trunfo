package com.ecosupertrunfo.repository;

import com.ecosupertrunfo.domain.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface GameRepository extends JpaRepository<Game, Long> {

    @Query("""
            SELECT g
            FROM Game g
            JOIN FETCH g.deck
            JOIN FETCH g.player
            WHERE g.id = :gameId
            """)
    Optional<Game> findByIdWithDeckAndPlayer(@Param("gameId") Long gameId);
}
