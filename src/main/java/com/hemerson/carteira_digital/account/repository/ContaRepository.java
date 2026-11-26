package com.hemerson.carteira_digital.account.repository;

import com.hemerson.carteira_digital.account.domain.Conta;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContaRepository extends JpaRepository<Conta, UUID> {
    List<Conta> findByUsuarioId(UUID usuarioId);
    boolean existsByNumero(String numero);
    Optional<Conta> findByIdAndUsuarioId(UUID id, UUID usuarioId);
    boolean existsByUsuarioId(UUID usuarioId);
    Optional<Conta> findByNumero(String numero);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Conta c where c.id = :id")
    Optional<Conta> buscarParaAtualizar(@Param("id") UUID id);
}