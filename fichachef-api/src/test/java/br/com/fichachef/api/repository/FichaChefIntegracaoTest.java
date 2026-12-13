package br.com.fichachef.api.repository;

import br.com.fichachef.api.dto.ingrediente.IngredienteRequestDTO;
import br.com.fichachef.api.dto.ingrediente.IngredienteResponseDTO;
import br.com.fichachef.api.dto.movimentacao.MovimentacaoRequestDTO;
import br.com.fichachef.api.dto.movimentacao.MovimentacaoResponseDTO;
import br.com.fichachef.api.dto.receita.ItemReceitaRequestDTO;
import br.com.fichachef.api.dto.receita.PrepararPratoRequestDTO;
import br.com.fichachef.api.dto.receita.ReceitaDetalheResponseDTO;
import br.com.fichachef.api.dto.receita.ReceitaRequestDTO;
import br.com.fichachef.api.exception.ConflitoDadosException;
import br.com.fichachef.api.exception.RegraNegocioException;
import br.com.fichachef.api.service.IngredienteService;
import br.com.fichachef.api.service.MovimentacaoEstoqueService;
import br.com.fichachef.api.service.ReceitaService;
import br.com.fichachef.model.enums.TipoMovimentacao;
import br.com.fichachef.model.enums.UnidadeMedida;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Teste de integração real contra H2 em modo MySQL executando as migrations V1 e V2 do Flyway,
 * validação de schema do Hibernate (ddl-auto=validate), constraints SQL e locks pessimistas.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class FichaChefIntegracaoTest {

    @Autowired
    private IngredienteService ingredienteService;

    @Autowired
    private ReceitaService receitaService;

    @Autowired
    private MovimentacaoEstoqueService movimentacaoService;

    @Autowired
    private IngredienteRepository ingredienteRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void fluxoCompletoDeCadastroAtualizacaoPreparoEExclusaoDeveRespeitarIntegridadeDoBanco() {
        // 1. Cadastra ingredientes com saldo inicial
        IngredienteResponseDTO pao = ingredienteService.cadastrar(new IngredienteRequestDTO(
                "Pão de Brioche", UnidadeMedida.UN, new BigDecimal("5.000"), new BigDecimal("2.000")
        ));
        IngredienteResponseDTO carne = ingredienteService.cadastrar(new IngredienteRequestDTO(
                "Carne Bovina", UnidadeMedida.KG, new BigDecimal("0.400"), new BigDecimal("0.200")
        ));

        // 2. Cadastra receita vinculando ambos os ingredientes
        ReceitaDetalheResponseDTO burger = receitaService.cadastrar(new ReceitaRequestDTO(
                "X-Burger FichaChef",
                "Grelhe a carne e monte no pão.",
                new BigDecimal("28.00"),
                List.of(
                        new ItemReceitaRequestDTO(pao.id(), new BigDecimal("1.000")),
                        new ItemReceitaRequestDTO(carne.id(), new BigDecimal("0.150"))
                )
        ));
        assertTrue(burger.disponivelParaPreparo());
        assertNotNull(burger.criadoEm());
        assertTrue(burger.itens().stream().allMatch(item -> item.itemId() != null));

        // 3. Atualiza a receita reutilizando o mesmo ingrediente (testa flush antes dos INSERTs na uk composta)
        ReceitaDetalheResponseDTO burgerAtualizado = receitaService.atualizar(burger.id(), new ReceitaRequestDTO(
                "X-Burger FichaChef",
                "Grelhe a carne ao ponto e monte no pão selado.",
                new BigDecimal("30.00"),
                List.of(
                        new ItemReceitaRequestDTO(pao.id(), new BigDecimal("1.000")),
                        new ItemReceitaRequestDTO(carne.id(), new BigDecimal("0.150"))
                )
        ));
        assertEquals(new BigDecimal("30.00"), burgerAtualizado.precoVenda());

        // 4. Bloqueio de exclusão de ingrediente em uso por receita
        assertThrows(ConflitoDadosException.class, () -> ingredienteService.excluir(carne.id()));

        // 5. Preparo de 2 porções: consome 2 UN de pão e 0.300 KG de carne (sobram 3 UN e 0.100 KG)
        ReceitaDetalheResponseDTO aposPreparo = receitaService.prepararPrato(
                burger.id(),
                new PrepararPratoRequestDTO(2)
        );
        // Agora carne tem 0.100 KG < 0.150 KG necessários -> prato fica indisponível
        assertFalse(aposPreparo.disponivelParaPreparo());

        // 6. Tentar preparar mais 1 porção falha atomicamente sem descontar o pão
        assertThrows(
                RegraNegocioException.class,
                () -> receitaService.prepararPrato(burger.id(), new PrepararPratoRequestDTO(1))
        );
        assertEquals(0, new BigDecimal("3.000").compareTo(
                ingredienteRepository.findById(pao.id()).orElseThrow().getSaldoEstoque()
        ));

        // 7. Registra ajuste negativo válido e valida preenchimento imediato de dataMovimentacao
        MovimentacaoResponseDTO ajuste = movimentacaoService.registrarMovimentacao(new MovimentacaoRequestDTO(
                pao.id(), TipoMovimentacao.AJUSTE, new BigDecimal("-1.000"), "Pão danificado"
        ));
        assertNotNull(ajuste.dataMovimentacao());
        assertEquals(0, new BigDecimal("2.000").compareTo(
                ingredienteRepository.findById(pao.id()).orElseThrow().getSaldoEstoque()
        ));

        // 8. Exclui a receita: ingredientes permanecem intactos e movimentações preservadas (receitaId = null)
        receitaService.excluir(burger.id());
        entityManager.flush();
        entityManager.clear();

        assertTrue(ingredienteRepository.existsById(pao.id()));
        assertTrue(ingredienteRepository.existsById(carne.id()));

        List<MovimentacaoResponseDTO> historicoCarne = movimentacaoService.listarHistorico(carne.id());
        assertEquals(2, historicoCarne.size());
        MovimentacaoResponseDTO movPreparo = historicoCarne.stream()
                .filter(m -> m.tipo() == TipoMovimentacao.PREPARO)
                .findFirst()
                .orElseThrow();
        assertNull(movPreparo.receitaId());
    }
}
