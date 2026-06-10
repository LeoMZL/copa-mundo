package com.copa.mundial.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "convocacao")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Convocacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Data da convocação é obrigatória")
    @Column(name = "data_convocacao", nullable = false)
    private LocalDate dataConvocacao;

    @Min(value = 1, message = "Quantidade deve ser pelo menos 1")
    @Column(nullable = false)
    private Integer quantidade;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "selecao_id", nullable = false)
    @NotNull(message = "Seleção é obrigatória")
    private Selecao selecao;
}
