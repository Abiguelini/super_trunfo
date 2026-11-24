package com.ecosupertrunfo.repository;

import com.ecosupertrunfo.domain.Deck;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeckRepository extends JpaRepository<Deck, Long> {

    List<Deck> findAllByOrderByIdAsc();
}
