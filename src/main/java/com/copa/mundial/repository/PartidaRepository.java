package com.copa.mundial.repository;

import com.copa.mundial.model.Partida;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PartidaRepository extends JpaRepository<Partida, Long> {

    // Partidas em ordem decrescente por data
    @Query("SELECT p FROM Partida p ORDER BY p.dataPartida DESC")
    List<Partida> findAllOrderByDataDesc();

    @Query("""
        SELECT p FROM Partida p
        WHERE p.dataPartida BETWEEN :inicio AND :fim
        ORDER BY p.dataPartida
    """)
    List<Partida> findByPeriodo(
        @Param("inicio") LocalDate inicio,
        @Param("fim") LocalDate fim
    );

    @Query("""
        SELECT p.selecao.id,
               SUM(p.quantidade),
               SUM(p.quantidade * p.selecao.valorPlantel)
        FROM Partida p
        WHERE p.dataPartida BETWEEN :inicio AND :fim
        GROUP BY p.selecao.id
    """)
    List<Object[]> resumoPorSelecaoNoPeriodo(
        @Param("inicio") LocalDate inicio,
        @Param("fim") LocalDate fim
    );

    // Seleções com mais escalados no período (top 3 campos: nome, qtd, valor)
    @Query("""
        SELECT p.selecao.nome,
               SUM(p.quantidade),
               SUM(p.quantidade * p.selecao.valorPlantel)
        FROM Partida p
        WHERE p.dataPartida BETWEEN :inicio AND :fim
        GROUP BY p.selecao.id, p.selecao.nome
        ORDER BY SUM(p.quantidade) DESC
    """)
    List<Object[]> maisEscaladasNoPeriodo(
        @Param("inicio") LocalDate inicio,
        @Param("fim") LocalDate fim
    );
}
