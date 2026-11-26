package org.example.farmaciaapisenai.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Medicamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "O nome do medicamento é obrigatório")
    @Column(nullable = false)
    private String nome;

    @NotBlank(message = "O princípio ativo é obrigatório")
    @Column(nullable = false)
    private String principioAtivo;

    @NotBlank(message = "O fabricante é obrigatório")
    @Column(nullable = false)
    private String fabricante;

    @NotNull(message = "O preço é obrigatório")
    @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero")
    @Column(nullable = false)
    private BigDecimal preco;

    @NotNull(message = "A quantidade em estoque é obrigatória")
    @Min(value = 0, message = "O estoque não pode ser negativo")
    @Column(nullable = false)
    private Integer quantidadeEstoque;

    @NotNull(message = "A data de validade é obrigatória")
    @Column(nullable = false)
    private LocalDate dataValidade;

    @Column(nullable = false)
    private boolean exigeReceita = false;
}
