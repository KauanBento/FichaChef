package br.com.fichachef.api.controller;

import br.com.fichachef.api.dto.movimentacao.MovimentacaoRequestDTO;
import br.com.fichachef.api.dto.movimentacao.MovimentacaoResponseDTO;
import br.com.fichachef.api.service.MovimentacaoEstoqueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controller REST responsável pelo recurso /api/movimentacoes (auditoria e ajustes de estoque).
 * Encaminha consultas de histórico e lançamentos manuais ao MovimentacaoEstoqueService.
 */
@RestController
@RequestMapping("/api/movimentacoes")
@Tag(name = "Movimentações de Estoque", description = "Consulta do histórico e registro manual de entradas, saídas e ajustes")
public class MovimentacaoEstoqueController {

    private final MovimentacaoEstoqueService movimentacaoEstoqueService;

    public MovimentacaoEstoqueController(MovimentacaoEstoqueService movimentacaoEstoqueService) {
        this.movimentacaoEstoqueService = movimentacaoEstoqueService;
    }

    /**
     * GET /api/movimentacoes?ingredienteId=...
     * Lista o histórico de movimentações ordenado da mais recente para a mais antiga,
     * com filtro opcional por ingrediente via query param.
     * Retorna HTTP 200 (OK).
     */
    @GetMapping
    @Operation(summary = "Listar histórico de movimentações", description = "Lista as movimentações da mais recente para a mais antiga, com filtro opcional por ingrediente.")
    public ResponseEntity<List<MovimentacaoResponseDTO>> listarHistorico(
            @RequestParam(required = false) Long ingredienteId
    ) {
        return ResponseEntity.ok(movimentacaoEstoqueService.listarHistorico(ingredienteId));
    }

    /**
     * POST /api/movimentacoes
     * Valida os campos obrigatórios (@Valid) e delega ao Service o registro de ENTRADA, SAIDA ou AJUSTE
     * (movimentações do tipo PREPARO são bloqueadas aqui e feitas exclusivamente via /api/receitas/{id}/preparar).
     * Retorna HTTP 201 (Created) com o registro de auditoria criado.
     */
    @PostMapping
    @Operation(summary = "Registrar movimentação manual", description = "Registra ENTRADA, SAIDA ou AJUSTE de estoque e atualiza o saldo do ingrediente.")
    public ResponseEntity<MovimentacaoResponseDTO> registrarMovimentacao(
            @Valid @RequestBody MovimentacaoRequestDTO dto
    ) {
        MovimentacaoResponseDTO registrada = movimentacaoEstoqueService.registrarMovimentacao(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(registrada);
    }
}
