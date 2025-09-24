package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends CrudRepository<User, UUID> {

    boolean existsByUsername(
            @NotBlank(message = "Username is required")
            @Size(min = 3, max = 64, message = "Username must be between 3 and 64 characters") String username
    );

    Optional<User> findByUsername(String username);

    Page<User> findAll(Pageable pageable);
}
