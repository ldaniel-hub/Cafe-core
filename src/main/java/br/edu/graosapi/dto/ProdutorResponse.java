package br.edu.graosapi.dto;

// DTO de saída que define os dados públicos retornados sobre um produtor.
public record ProdutorResponse(Long id, String nome, String email, String municipio) {}
