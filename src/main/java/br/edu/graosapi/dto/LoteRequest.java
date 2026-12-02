package br.edu.graosapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// DTO de entrada: aceita apenas os dados necessários para criar ou atualizar um lote.
public record LoteRequest(
    @NotBlank String codigo,
    @NotBlank String variedade,
    @NotNull Long produtorId
) {}
