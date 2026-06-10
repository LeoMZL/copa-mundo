package com.copa.mundial.repository;

import com.copa.mundial.model.Convocacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ConvocacaoRepository extends JpaRepository<Convocacao, Long> {

    @Query("""
        SELECT c FROM Convocacao c
        WHERE c.dataConvocacao BETWEEN :inicio AND :fim
        ORDER BY c.dataConvocacao
    """)
    List<Convocacao> findByPeriodo(
        @Param("inicio") LocalDate inicio,
        @Param("fim") LocalDate fim
    );

    @Query("""
        SELECT c.selecao.id,
               SUM(c.quantidade),
               SUM(c.quantidade * c.selecao.valorPlantel)
        FROM Convocacao c
        WHERE c.dataConvocacao BETWEEN :inicio AND :fim
        GROUP BY c.selecao.id
    """)
    List<Object[]> resumoPorSelecaoNoPeriodo(
        @Param("inicio") LocalDate inicio,
        @Param("fim") LocalDate fim
    );
}
