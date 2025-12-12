package com.nexos.backend.repository;

import com.nexos.backend.entity.CardEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ICardRepository extends JpaRepository<CardEntity, Long> {

    Optional<CardEntity> findByNumberCard(String numberCard);
}
