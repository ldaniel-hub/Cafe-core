package br.edu.graosapi.dto;

import java.math.BigDecimal;

// DTO de saída que apresenta o lote sem expor diretamente a entidade JPA relacionada.
public record LoteResponse(Long id, String codigo, String variedade, BigDecimal quantidadeKg, Long produtorId) {}
