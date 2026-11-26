package org.example.farmaciaapisenai.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ItemVendaRequest(
    @NotNull(message = "O ID do medicamento é obrigatório")
    Integer medicamentoId,

    @NotNull(message = "A quantidade é obrigatória")
    @Min(value = 1, message = "A quantidade mínima por item é 1")
    Integer quantidade
) {}
