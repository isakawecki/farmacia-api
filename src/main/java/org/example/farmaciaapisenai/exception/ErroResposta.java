package org.example.farmaciaapisenai.exception;

import java.time.LocalDateTime;
import java.util.Map;

public record ErroResposta(
    LocalDateTime timestamp,
    int status,
    String erro,
    String mensagem,
    Map<String, String> detalhesValidacao
) {}
