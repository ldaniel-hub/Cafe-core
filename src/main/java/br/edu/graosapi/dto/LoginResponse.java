package br.edu.graosapi.dto;

// DTO de saída com o bearer token e o tempo de vida em segundos.
public record LoginResponse(String accessToken, String tokenType, long expiresIn) {}
