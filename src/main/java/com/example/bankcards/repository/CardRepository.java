package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CardRepository extends CrudRepository<Card, UUID> {

    Optional<Card> findById(UUID id);

    Page<Card> findAll(Pageable pageable);

    Page<Card> findAllByCardOwner(User user, Pageable pageable);

    Boolean existsByCardNumberEncrypted(String cardNumber);
}
