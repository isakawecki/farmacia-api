package org.example.farmaciaapisenai.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record VendaRequest(
    @NotNull(message = "O ID do cliente é obrigatório")
    Integer clienteId,

    String crmMedico,

    @NotEmpty(message = "A venda deve conter pelo menos um item")
    @Valid
    List<ItemVendaRequest> itens
) {}
