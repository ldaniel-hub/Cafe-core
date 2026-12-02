package br.edu.graosapi.repository;

import br.edu.graosapi.model.Lote;
import org.springframework.data.jpa.repository.JpaRepository;

// JpaRepository fornece operações CRUD; o Spring deriva a consulta pelo nome do método.
public interface LoteRepository extends JpaRepository<Lote, Long> {
    // Verifica se há lotes associados antes de permitir a exclusão de um produtor.
    boolean existsByProdutorId(Long produtorId);
}
