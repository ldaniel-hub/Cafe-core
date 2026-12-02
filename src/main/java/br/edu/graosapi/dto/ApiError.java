package br.edu.graosapi.dto;

import java.time.Instant;
import java.util.Map;

// Formato único das respostas de erro da API, incluindo erros específicos por campo.
public record ApiError(Instant timestamp, int status, String error, String message, Map<String, String> campos) {}
