package br.edu.graosapi.controller;

import br.edu.graosapi.dto.LoteRequest;
import br.edu.graosapi.dto.LoteResponse;
import br.edu.graosapi.dto.MovimentacaoRequest;
import br.edu.graosapi.model.Lote;
import br.edu.graosapi.service.LoteService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lotes")
// Camada HTTP: traduz requisições REST em chamadas aos serviços de lote.
public class LoteController {
    private final LoteService service;

    // Injeção por construtor deixa explícita a dependência do serviço.
    public LoteController(LoteService service) {
        this.service = service;
    }

    // Lista lotes e converte entidades em objetos de resposta.
    @GetMapping
    public List<LoteResponse> listar() {
        return service.listar().stream().map(this::converter).toList();
    }

    // Busca um lote pelo ID informado no caminho da URL.
    @GetMapping("/{id}")
    public LoteResponse buscar(@PathVariable Long id) {
        return converter(service.buscarPorId(id));
    }

    // Valida o corpo recebido, cria o lote e devolve 201 com o endereço do recurso.
    @PostMapping
    public ResponseEntity<LoteResponse> cadastrar(@Valid @RequestBody LoteRequest request) {
        Lote salvo = service.cadastrar(request);
        return ResponseEntity.created(URI.create("/api/lotes/" + salvo.getId())).body(converter(salvo));
    }

    // Substitui os dados editáveis do lote identificado pelo caminho.
    @PutMapping("/{id}")
    public LoteResponse atualizar(@PathVariable Long id, @Valid @RequestBody LoteRequest request) {
        return converter(service.atualizar(id, request));
    }

    // Registra entrada ou saída no estoque do lote.
    @PostMapping("/{id}/movimentacoes")
    public LoteResponse movimentar(@PathVariable Long id, @Valid @RequestBody MovimentacaoRequest request) {
        return converter(service.movimentar(id, request));
    }

    // Remove o lote e responde 204 quando a operação termina sem corpo.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }

    // Evita expor a entidade JPA diretamente na API.
    private LoteResponse converter(Lote lote) {
        return new LoteResponse(lote.getId(), lote.getCodigo(), lote.getVariedade(),
            lote.getQuantidadeKg(), lote.getProdutor().getId());
    }
}
