package br.edu.graosapi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

// DTO de entrada com validações declarativas para os dados do produtor.
public record ProdutorRequest(
    @NotBlank String nome,
    @NotBlank @Email String email,
    @NotBlank String municipio
) {}
