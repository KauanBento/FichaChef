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

@RestController
@RequestMapping("/api/receitas")
@Tag(name = "Receitas", description = "Gerenciamento do cardápio, fichas técnicas e preparo de pratos")
public class ReceitaController {

    private final ReceitaService receitaService;

    public ReceitaController(ReceitaService receitaService) {
        this.receitaService = receitaService;
    }

    @GetMapping
    @Operation(summary = "Listar receitas do cardápio", description = "Retorna as receitas ordenadas por nome com indicador de disponibilidade em estoque.")
    public ResponseEntity<List<ReceitaResumoResponseDTO>> listarTodas(
            @RequestParam(required = false) String nome
    ) {
        return ResponseEntity.ok(receitaService.listarTodas(nome));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar ficha técnica completa", description = "Retorna os dados da receita, modo de preparo e saldos de cada ingrediente.")
    public ResponseEntity<ReceitaDetalheResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(receitaService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Cadastrar receita", description = "Cria uma nova receita com sua lista de ingredientes sem duplicidade.")
    public ResponseEntity<ReceitaDetalheResponseDTO> cadastrar(
            @Valid @RequestBody ReceitaRequestDTO dto
    ) {
        ReceitaDetalheResponseDTO criada = receitaService.cadastrar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar receita", description = "Atualiza os dados e substitui a composição de ingredientes da receita.")
    public ResponseEntity<ReceitaDetalheResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ReceitaRequestDTO dto
    ) {
        return ResponseEntity.ok(receitaService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir receita", description = "Exclui a receita e seus vínculos de composição mantendo os ingredientes no catálogo.")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        receitaService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/preparar")
    @Operation(summary = "Preparar porções do prato", description = "Desconta atomicamente os insumos do estoque e grava o histórico de movimentações.")
    public ResponseEntity<ReceitaDetalheResponseDTO> prepararPrato(
            @PathVariable Long id,
            @Valid @RequestBody PrepararPratoRequestDTO dto
    ) {
        return ResponseEntity.ok(receitaService.prepararPrato(id, dto));
    }
}
