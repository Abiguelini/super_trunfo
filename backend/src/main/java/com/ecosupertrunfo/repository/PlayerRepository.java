package com.ecosupertrunfo.repository;

import com.ecosupertrunfo.domain.Player;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerRepository extends JpaRepository<Player, Long> {
}
