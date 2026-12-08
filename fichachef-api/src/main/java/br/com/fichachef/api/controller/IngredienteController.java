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

/**
 * Controller REST responsável por expor o recurso /api/ingredientes.
 * @RestController combina @Controller e @ResponseBody, serializando os retornos automaticamente em JSON.
 * Toda regra de negócio, validação de unicidade e transação fica delegada ao IngredienteService;
 * eventuais exceções lançadas pelo Service são convertidas em respostas HTTP pelo GlobalExceptionHandler.
 */
@RestController
@RequestMapping("/api/ingredientes")
@Tag(name = "Ingredientes", description = "Cadastro e gestão do catálogo de insumos e saldos de estoque")
public class IngredienteController {

    private final IngredienteService ingredienteService;

    // Injeção de dependência via construtor (prática recomendada no Spring)
    public IngredienteController(IngredienteService ingredienteService) {
        this.ingredienteService = ingredienteService;
    }

    /**
     * GET /api/ingredientes?nome=...
     * @RequestParam(required = false) permite listar todos os insumos ou filtrar por trecho do nome.
     * Retorna HTTP 200 (OK) com a lista de DTOs resumidos.
     */
    @GetMapping
    @Operation(summary = "Listar ingredientes", description = "Retorna todos os ingredientes ordenados por nome ou filtrados por trecho do nome.")
    public ResponseEntity<List<IngredienteResponseDTO>> listarTodos(
            @RequestParam(required = false) String nome
    ) {
        return ResponseEntity.ok(ingredienteService.listarTodos(nome));
    }

    /**
     * GET /api/ingredientes/{id}
     * @PathVariable extrai o ID da URL e delega ao Service a busca completa (incluindo receitas dependentes).
     * Retorna HTTP 200 (OK) se encontrado, ou HTTP 404 via GlobalExceptionHandler se inexistente.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Buscar ingrediente por ID", description = "Retorna os detalhes do insumo e a lista de receitas que o utilizam.")
    public ResponseEntity<IngredienteDetalheResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(ingredienteService.buscarPorId(id));
    }

    /**
     * POST /api/ingredientes
     * @RequestBody desserializa o JSON enviado no corpo da requisição e @Valid dispara as validações
     * do Bean Validation antes de chamar o Service.
     * Retorna HTTP 201 (Created) com o ingrediente recém-criado.
     */
    @PostMapping
    @Operation(summary = "Cadastrar ingrediente", description = "Cria um novo insumo no catálogo e registra entrada automática caso informe saldo inicial positivo.")
    public ResponseEntity<IngredienteResponseDTO> cadastrar(
            @Valid @RequestBody IngredienteRequestDTO dto
    ) {
        IngredienteResponseDTO criado = ingredienteService.cadastrar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    /**
     * PUT /api/ingredientes/{id}
     * Atualiza os dados cadastrais do ingrediente (nome, unidade de medida e estoque mínimo).
     * Retorna HTTP 200 (OK) com o registro atualizado.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar ingrediente", description = "Atualiza nome, unidade de medida e estoque mínimo do ingrediente.")
    public ResponseEntity<IngredienteResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody IngredienteRequestDTO dto
    ) {
        return ResponseEntity.ok(ingredienteService.atualizar(id, dto));
    }

    /**
     * DELETE /api/ingredientes/{id}
     * Delega ao Service a verificação das travas de integridade (uso em receitas ou histórico de movimentações).
     * Em caso de sucesso, retorna HTTP 204 (No Content), padrão REST para exclusões sem corpo de resposta.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir ingrediente", description = "Remove o ingrediente se não estiver vinculado a receitas ou histórico de movimentações.")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        ingredienteService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
