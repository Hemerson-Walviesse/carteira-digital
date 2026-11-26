package com.hemerson.carteira_digital.account.repository;

import com.hemerson.carteira_digital.account.domain.Lancamento;
import com.hemerson.carteira_digital.account.domain.TipoLancamento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public interface LancamentoRepository extends JpaRepository<Lancamento, UUID> {

    @Query("""
           select l from Lancamento l
           where l.contaId = :contaId
             and l.criadoEm >= :inicio
             and l.criadoEm < :fim
           order by l.criadoEm desc
           """)
    Page<Lancamento> buscarExtrato(@Param("contaId") UUID contaId,
                                   @Param("inicio") OffsetDateTime inicio,
                                   @Param("fim") OffsetDateTime fim,
                                   Pageable pageable);
    @Query("""
           select coalesce(sum(l.valor), 0) from Lancamento l
           where l.contaId = :contaId
             and l.tipo = :tipo
             and l.criadoEm >= :desde
           """)
    BigDecimal somarPorTipoDesde(@Param("contaId") UUID contaId,
                                 @Param("tipo") TipoLancamento tipo,
                                 @Param("desde") OffsetDateTime desde);
}