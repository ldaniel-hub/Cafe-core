package br.edu.graosapi.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

// DTO de entrada de movimentação; a quantidade deve ser maior que zero.
public record MovimentacaoRequest(
    @NotNull TipoMovimentacao tipo,
    @NotNull @DecimalMin(value = "0.0", inclusive = false) BigDecimal quantidadeKg
) {}
