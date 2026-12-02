package br.edu.graosapi.repository;

import br.edu.graosapi.model.Produtor;
import org.springframework.data.jpa.repository.JpaRepository;

// Herda operações de persistência e consulta para Produtor, usando Long como tipo do ID.
public interface ProdutorRepository extends JpaRepository<Produtor, Long> {}
