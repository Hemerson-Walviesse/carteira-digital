package com.hemerson.carteira_digital.account.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Immutable
@Table(name = "lancamento")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Lancamento {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "transacao_id", nullable = false, updatable = false)
    private UUID transacaoId;

    @Column(name = "conta_id", nullable = false, updatable = false)
    private UUID contaId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10, updatable = false)
    private TipoLancamento tipo;

    @Column(nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal valor;

    @Column(name = "saldo_apos", nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal saldoApos;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    public Lancamento(UUID transacaoId, UUID contaId, TipoLancamento tipo,
                      BigDecimal valor, BigDecimal saldoApos) {
        this.transacaoId = transacaoId;
        this.contaId = contaId;
        this.tipo = tipo;
        this.valor = valor;
        this.saldoApos = saldoApos;
    }

    @PrePersist
    void prePersist() {
        this.criadoEm = OffsetDateTime.now(ZoneOffset.UTC);
    }
}