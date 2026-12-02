package br.edu.graosapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
// Ponto de entrada: habilita a configuração automática e a busca de componentes do Spring.
public class GraosApiApplication {
    public static void main(String[] args) {
        // Inicializa o contexto Spring e inicia o servidor web embutido.
        SpringApplication.run(GraosApiApplication.class, args);
    }
}
