package com.hemerson.carteira_digital.transaction.repository;

import com.hemerson.carteira_digital.transaction.domain.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TransacaoRepository extends JpaRepository<Transacao, UUID> {
    Optional<Transacao> findByIdempotencyKey(String idempotencyKey);
}