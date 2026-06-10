package com.copa.mundial.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "selecao")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Selecao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome da seleção é obrigatório")
    @Column(nullable = false)
    private String nome;

    @NotBlank(message = "Grupo é obrigatório")
    @Column(nullable = false)
    private String grupo;

    private String fase;

    @Min(value = 0, message = "Gols marcados não podem ser negativos")
    @Column(name = "gols_marcados")
    private Integer golsMarcados = 0;

    @Min(value = 0, message = "Gols sofridos não podem ser negativos")
    @Column(name = "gols_sofridos")
    private Integer golsSofridos = 0;

    @DecimalMin(value = "0.01", message = "Valor do plantel deve ser maior que zero")
    @Column(name = "valor_plantel")
    private Double valorPlantel;

    @Column(name = "jogadores_disponiveis")
    private Integer jogadoresDisponiveis = 0;
}
