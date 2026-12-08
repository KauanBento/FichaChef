package br.com.fichachef.api.controller;

import br.com.fichachef.api.dto.ingrediente.IngredienteDetalheResponseDTO;
import br.com.fichachef.api.dto.ingrediente.IngredienteRequestDTO;
import br.com.fichachef.api.dto.ingrediente.IngredienteResponseDTO;
import br.com.fichachef.api.service.IngredienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ingredientes")
@Tag(name = "Ingredientes", description = "Cadastro e gestão do catálogo de insumos e saldos de estoque")
public class IngredienteController {

    private final IngredienteService ingredienteService;

    public IngredienteController(IngredienteService ingredienteService) {
        this.ingredienteService = ingredienteService;
    }

    @GetMapping
    @Operation(summary = "Listar ingredientes", description = "Retorna todos os ingredientes ordenados por nome ou filtrados por trecho do nome.")
    public ResponseEntity<List<IngredienteResponseDTO>> listarTodos(
            @RequestParam(required = false) String nome
    ) {
        return ResponseEntity.ok(ingredienteService.listarTodos(nome));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar ingrediente por ID", description = "Retorna os detalhes do insumo e a lista de receitas que o utilizam.")
    public ResponseEntity<IngredienteDetalheResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(ingredienteService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Cadastrar ingrediente", description = "Cria um novo insumo no catálogo e registra entrada automática caso informe saldo inicial positivo.")
    public ResponseEntity<IngredienteResponseDTO> cadastrar(
            @Valid @RequestBody IngredienteRequestDTO dto
    ) {
        IngredienteResponseDTO criado = ingredienteService.cadastrar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar ingrediente", description = "Atualiza nome, unidade de medida e estoque mínimo do ingrediente.")
    public ResponseEntity<IngredienteResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody IngredienteRequestDTO dto
    ) {
        return ResponseEntity.ok(ingredienteService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir ingrediente", description = "Remove o ingrediente se não estiver vinculado a receitas ou histórico de movimentações.")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        ingredienteService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
