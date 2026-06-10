package com.copa.mundial.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// ── Valor do plantel por grupo ──────────────────────────────────────────────
public class DTOs {

    @Data @AllArgsConstructor @NoArgsConstructor
    public static class ValorPorGrupoDTO {
        private String grupo;
        private Double valorTotalPlantel;
    }

    // ── Histórico de convocações e partidas no período (7 campos) ────────────
    @Data @AllArgsConstructor @NoArgsConstructor
    public static class HistoricoDTO {
        private String nomeSelecao;          // 1
        private String grupo;                // 2
        private Long totalConvocacoes;       // 3
        private Long totalPartidas;          // 4
        private Long saldoPeriodo;           // 5 = convocações - partidas
        private Double valorTotalConvocacoes;// 6
        private Double valorTotalPartidas;   // 7
    }

    // ── Mais escaladas no período (3 campos) ─────────────────────────────────
    @Data @AllArgsConstructor @NoArgsConstructor
    public static class MaisEscaladaDTO {
        private String nomeSelecao;          // 1
        private Long quantidadeTotalEscalada;// 2
        private Double valorTotalFinanceiro; // 3
    }

    // ── Limites mínimo e máximo ───────────────────────────────────────────────
    @Data @AllArgsConstructor @NoArgsConstructor
    public static class LimiteDTO {
        private Long id;
        private String nome;
        private String grupo;
        private Integer jogadoresDisponiveis;
        private Long totalConvocados;
        private String tipoLimite;           // "MINIMO" ou "MAXIMO"
        private Double percentualNivel;      // % em relação ao limite (0 ou 100)
    }
}
