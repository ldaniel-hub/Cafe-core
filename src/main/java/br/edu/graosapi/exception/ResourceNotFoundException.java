package br.edu.graosapi.exception;

// Exceção de domínio usada quando a busca por um recurso não encontra resultado.
public class ResourceNotFoundException extends RuntimeException {
    // Encaminha uma mensagem descritiva para o handler global.
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
