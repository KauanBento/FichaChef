package br.com.fichachef.api.controller;

import br.com.fichachef.api.dto.receita.PrepararPratoRequestDTO;
import br.com.fichachef.api.dto.receita.ReceitaDetalheResponseDTO;
import br.com.fichachef.api.dto.receita.ReceitaRequestDTO;
import br.com.fichachef.api.dto.receita.ReceitaResumoResponseDTO;
import br.com.fichachef.api.service.ReceitaService;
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
 * Controller REST responsável pelo recurso /api/receitas (cardápio, fichas técnicas e preparo de pratos).
 * Recebe e valida os DTOs HTTP e delega toda a lógica transacional para o ReceitaService.
 */
@RestController
@RequestMapping("/api/receitas")
@Tag(name = "Receitas", description = "Gerenciamento do cardápio, fichas técnicas e preparo de pratos")
public class ReceitaController {

    private final ReceitaService receitaService;

    public ReceitaController(ReceitaService receitaService) {
        this.receitaService = receitaService;
    }

    /**
     * GET /api/receitas?nome=...
     * Lista o cardápio (completo ou filtrado por nome) com o indicador de disponibilidade de estoque.
     * Retorna HTTP 200 (OK).
     */
    @GetMapping
    @Operation(summary = "Listar receitas do cardápio", description = "Retorna as receitas ordenadas por nome com indicador de disponibilidade em estoque.")
    public ResponseEntity<List<ReceitaResumoResponseDTO>> listarTodas(
            @RequestParam(required = false) String nome
    ) {
        return ResponseEntity.ok(receitaService.listarTodas(nome));
    }

    /**
     * GET /api/receitas/{id}
     * Retorna a ficha técnica completa (modo de preparo, composição e saldo atual de cada insumo).
     * Retorna HTTP 200 (OK) ou HTTP 404 caso o ID não exista.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Buscar ficha técnica completa", description = "Retorna os dados da receita, modo de preparo e saldos de cada ingrediente.")
    public ResponseEntity<ReceitaDetalheResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(receitaService.buscarPorId(id));
    }

    /**
     * POST /api/receitas
     * Valida o DTO (@Valid) e delega ao Service a criação da receita com seus itens sem duplicidade.
     * Retorna HTTP 201 (Created) com a ficha técnica criada.
     */
    @PostMapping
    @Operation(summary = "Cadastrar receita", description = "Cria uma nova receita com sua lista de ingredientes sem duplicidade.")
    public ResponseEntity<ReceitaDetalheResponseDTO> cadastrar(
            @Valid @RequestBody ReceitaRequestDTO dto
    ) {
        ReceitaDetalheResponseDTO criada = receitaService.cadastrar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    /**
     * PUT /api/receitas/{id}
     * Substitui os dados e a composição de insumos da receita identificada por {id}.
     * Retorna HTTP 200 (OK) com a ficha técnica atualizada.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Atualizar receita", description = "Atualiza os dados e substitui a composição de ingredientes da receita.")
    public ResponseEntity<ReceitaDetalheResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ReceitaRequestDTO dto
    ) {
        return ResponseEntity.ok(receitaService.atualizar(id, dto));
    }

    /**
     * DELETE /api/receitas/{id}
     * Exclui a receita e seus itens associados mantendo todos os ingredientes intactos no catálogo.
     * Retorna HTTP 204 (No Content).
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir receita", description = "Exclui a receita e seus vínculos de composição mantendo os ingredientes no catálogo.")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        receitaService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * POST /api/receitas/{id}/preparar
     * Rota de ação que aciona a baixa atômica ("tudo ou nada") dos insumos necessários para N porções
     * e registra a auditoria em movimentacoes_estoque.
     * Retorna HTTP 200 (OK) com a ficha técnica atualizada (já refletindo os novos saldos em estoque).
     */
    @PostMapping("/{id}/preparar")
    @Operation(summary = "Preparar porções do prato", description = "Desconta atomicamente os insumos do estoque e grava o histórico de movimentações.")
    public ResponseEntity<ReceitaDetalheResponseDTO> prepararPrato(
            @PathVariable Long id,
            @Valid @RequestBody PrepararPratoRequestDTO dto
    ) {
        return ResponseEntity.ok(receitaService.prepararPrato(id, dto));
    }
}
