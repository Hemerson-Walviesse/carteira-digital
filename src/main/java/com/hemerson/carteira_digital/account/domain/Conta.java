package com.hemerson.carteira_digital.account.domain;

import com.hemerson.carteira_digital.shared.exception.RegraNegocioException;
import com.hemerson.carteira_digital.shared.exception.SaldoInsuficienteException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table(name = "conta")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Conta {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "usuario_id", nullable = false)
    private UUID usuarioId;

    @Column(nullable = false, length = 4)
    private String agencia = "0001";

    @Column(nullable = false, unique = true, length = 10)
    private String numero;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal saldo = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusConta status = StatusConta.ATIVA;

    @Version
    private Long version;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    public Conta(UUID usuarioId, String numero) {
        this.usuarioId = usuarioId;
        this.numero = numero;
    }

    public void debitar(BigDecimal valor) {
        validarMovimentacao(valor);
        if (saldo.compareTo(valor) < 0) {
            throw new SaldoInsuficienteException();
        }
        this.saldo = this.saldo.subtract(valor);
    }

    public void creditar(BigDecimal valor) {
        validarMovimentacao(valor);
        this.saldo = this.saldo.add(valor);
    }

    private void validarMovimentacao(BigDecimal valor) {
        if (status != StatusConta.ATIVA) {
            throw new RegraNegocioException("Conta não está ativa");
        }
        if (valor == null || valor.signum() <= 0) {
            throw new RegraNegocioException("O valor deve ser positivo");
        }
    }

    @PrePersist
    void prePersist() {
        this.criadoEm = OffsetDateTime.now(ZoneOffset.UTC);
    }
}