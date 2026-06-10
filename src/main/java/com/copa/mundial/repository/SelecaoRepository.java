package com.copa.mundial.repository;

import com.copa.mundial.model.Selecao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SelecaoRepository extends JpaRepository<Selecao, Long> {

    // Valor total do plantel por grupo (considerando total de convocados × valor)
    @Query("""
        SELECT s.grupo,
               SUM(s.valorPlantel * COALESCE(
                   (SELECT SUM(c.quantidade) FROM Convocacao c WHERE c.selecao = s), 0
               ))
        FROM Selecao s
        GROUP BY s.grupo
        ORDER BY s.grupo
    """)
    List<Object[]> valorTotalPorGrupo();

    // Seleções nos limites (0 disponíveis = mínimo / 100 convocados = máximo)
    @Query("""
        SELECT s,
               COALESCE((SELECT SUM(c.quantidade) FROM Convocacao c WHERE c.selecao = s), 0)
        FROM Selecao s
        WHERE s.jogadoresDisponiveis = 0
           OR COALESCE((SELECT SUM(c.quantidade) FROM Convocacao c WHERE c.selecao = s), 0) >= 100
    """)
    List<Object[]> selecoesPorLimites();
}
