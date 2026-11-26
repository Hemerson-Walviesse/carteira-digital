package com.hemerson.carteira_digital.transaction.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "transacao")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Transacao {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, updatable = false)
    private TipoTransacao tipo;

    @Column(nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal valor;

    @Column(name = "conta_origem_id", updatable = false)
    private UUID contaOrigemId;

    @Column(name = "conta_destino_id", updatable = false)
    private UUID contaDestinoId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusTransacao status = StatusTransacao.PENDENTE;

    @Column(name = "idempotency_key", length = 80, unique = true, updatable = false)
    private String idempotencyKey;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    public static Transacao transferencia(UUID origemId, UUID destinoId,
                                          BigDecimal valor, String idempotencyKey) {
        Transacao t = new Transacao();
        t.tipo = TipoTransacao.TRANSFERENCIA;
        t.contaOrigemId = origemId;
        t.contaDestinoId = destinoId;
        t.valor = valor;
        t.idempotencyKey = idempotencyKey;
        return t;
    }

    public static Transacao deposito(UUID destinoId, BigDecimal valor) {
        Transacao t = new Transacao();
        t.tipo = TipoTransacao.DEPOSITO;
        t.contaDestinoId = destinoId;
        t.valor = valor;
        return t;
    }

    public void concluir() {
        if (status != StatusTransacao.PENDENTE) {
            throw new IllegalStateException("Só transações pendentes podem ser concluídas");
        }
        this.status = StatusTransacao.CONCLUIDA;
    }

    public boolean mesmaOperacao(UUID origemId, UUID destinoId, BigDecimal valor) {
        return Objects.equals(contaOrigemId, origemId)
                && Objects.equals(contaDestinoId, destinoId)
                && this.valor.compareTo(valor) == 0;
    }

    @PrePersist
    void prePersist() {
        this.criadoEm = OffsetDateTime.now(ZoneOffset.UTC);
    }
}