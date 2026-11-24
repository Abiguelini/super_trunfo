package com.ecosupertrunfo.repository;

import com.ecosupertrunfo.domain.Attribute;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttributeRepository extends JpaRepository<Attribute, Long> {

    List<Attribute> findAllByDeckIdOrderByDisplayOrderAsc(Long deckId);
}
