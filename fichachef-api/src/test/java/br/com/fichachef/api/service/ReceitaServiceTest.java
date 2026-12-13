package br.com.fichachef.api.service;

import br.com.fichachef.api.dto.receita.ItemReceitaRequestDTO;
import br.com.fichachef.api.dto.receita.PrepararPratoRequestDTO;
import br.com.fichachef.api.dto.receita.ReceitaDetalheResponseDTO;
import br.com.fichachef.api.dto.receita.ReceitaRequestDTO;
import br.com.fichachef.api.dto.receita.ReceitaResumoResponseDTO;
import br.com.fichachef.api.exception.ConflitoDadosException;
import br.com.fichachef.api.exception.RecursoNaoEncontradoException;
import br.com.fichachef.api.exception.RegraNegocioException;
import br.com.fichachef.api.repository.IngredienteRepository;
import br.com.fichachef.api.repository.ItemReceitaRepository;
import br.com.fichachef.api.repository.MovimentacaoEstoqueRepository;
import br.com.fichachef.api.repository.ReceitaRepository;
import br.com.fichachef.model.Ingrediente;
import br.com.fichachef.model.ItemReceita;
import br.com.fichachef.model.MovimentacaoEstoque;
import br.com.fichachef.model.Receita;
import br.com.fichachef.model.enums.TipoMovimentacao;
import br.com.fichachef.model.enums.UnidadeMedida;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReceitaServiceTest {

    @Mock
    private ReceitaRepository receitaRepository;

    @Mock
    private IngredienteRepository ingredienteRepository;

    @Mock
    private ItemReceitaRepository itemReceitaRepository;

    @Mock
    private MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;

    @InjectMocks
    private ReceitaService receitaService;

    @Test
    void listarTodasDeveCalcularDisponibilidadeConformeSaldoDosItens() {
        Ingrediente pao = criarIngrediente(1L, "Pão", UnidadeMedida.UN, "10.000");
        Ingrediente carne = criarIngrediente(2L, "Carne", UnidadeMedida.KG, "0.100");
        Receita burger = criarReceitaComItens(10L, "X-Burger", "28.00", List.of(
                criarItem(100L, pao, "1.000"),
                criarItem(101L, carne, "0.150")
        ));

        when(receitaRepository.findAllByOrderByNomeAsc()).thenReturn(List.of(burger));

        List<ReceitaResumoResponseDTO> lista = receitaService.listarTodas(null);

        assertEquals(1, lista.size());
        assertEquals(2, lista.getFirst().quantidadeIngredientes());
        assertFalse(lista.getFirst().disponivelParaPreparo());
    }

    @Test
    void cadastrarComIngredienteDuplicadoNaMesmaReceitaDeveLancarConflito() {
        ReceitaRequestDTO dto = new ReceitaRequestDTO(
                "X-Burger",
                "Grelhar e montar.",
                new BigDecimal("28.00"),
                List.of(
                        new ItemReceitaRequestDTO(1L, new BigDecimal("1.000")),
                        new ItemReceitaRequestDTO(1L, new BigDecimal("2.000"))
                )
        );
        when(receitaRepository.existsByNomeIgnoreCase("X-Burger")).thenReturn(false);

        assertThrows(ConflitoDadosException.class, () -> receitaService.cadastrar(dto));
        verify(receitaRepository, never()).save(any());
    }

    @Test
    void cadastrarComNomeDuplicadoDeveLancarConflito() {
        ReceitaRequestDTO dto = new ReceitaRequestDTO(
                "X-Burger",
                "Grelhar e montar.",
                new BigDecimal("28.00"),
                List.of(new ItemReceitaRequestDTO(1L, BigDecimal.ONE))
        );
        when(receitaRepository.existsByNomeIgnoreCase("X-Burger")).thenReturn(true);

        assertThrows(ConflitoDadosException.class, () -> receitaService.cadastrar(dto));
    }

    @Test
    void atualizarDeveLimparItensAntigosComFlushAntesDeInserirNovos() {
        Ingrediente pao = criarIngrediente(1L, "Pão", UnidadeMedida.UN, "10.000");
        Ingrediente queijo = criarIngrediente(3L, "Queijo", UnidadeMedida.KG, "2.000");
        Receita existente = criarReceitaComItens(10L, "X-Burger", "28.00", List.of(
                criarItem(100L, pao, "1.000")
        ));

        ReceitaRequestDTO dto = new ReceitaRequestDTO(
                "X-Burger Especial",
                "Novo modo de preparo.",
                new BigDecimal("32.00"),
                List.of(new ItemReceitaRequestDTO(3L, new BigDecimal("0.080")))
        );

        when(receitaRepository.findWithItensById(10L)).thenReturn(Optional.of(existente));
        when(receitaRepository.existsByNomeIgnoreCaseAndIdNot("X-Burger Especial", 10L)).thenReturn(false);
        when(ingredienteRepository.findById(3L)).thenReturn(Optional.of(queijo));
        when(receitaRepository.saveAndFlush(existente)).thenReturn(existente);

        ReceitaDetalheResponseDTO atualizado = receitaService.atualizar(10L, dto);

        assertEquals("X-Burger Especial", atualizado.nome());
        assertEquals(1, atualizado.itens().size());
        assertEquals(3L, atualizado.itens().getFirst().ingredienteId());
        verify(receitaRepository, times(2)).saveAndFlush(existente);
    }

    @Test
    void prepararPratoDeveDescontarEstoqueDeTodosOsInsumosEGravarAuditoria() {
        Ingrediente pao = criarIngrediente(1L, "Pão de Brioche", UnidadeMedida.UN, "10.000");
        Ingrediente carne = criarIngrediente(2L, "Carne Bovina", UnidadeMedida.KG, "1.000");
        Receita burger = criarReceitaComItens(10L, "X-Burger FichaChef", "28.00", List.of(
                criarItem(100L, pao, "1.000"),
                criarItem(101L, carne, "0.150")
        ));

        when(receitaRepository.existsById(10L)).thenReturn(true);
        when(itemReceitaRepository.findIngredienteIdsByReceitaIdOrderByIngredienteIdAsc(10L))
                .thenReturn(List.of(1L, 2L));
        when(ingredienteRepository.findAllByIdInForUpdate(List.of(1L, 2L)))
                .thenReturn(List.of(pao, carne));
        when(receitaRepository.findWithItensById(10L)).thenReturn(Optional.of(burger));

        ReceitaDetalheResponseDTO resposta = receitaService.prepararPrato(10L, new PrepararPratoRequestDTO(3));

        assertEquals(new BigDecimal("7.000"), pao.getSaldoEstoque());
        assertEquals(new BigDecimal("0.550"), carne.getSaldoEstoque());
        assertTrue(resposta.disponivelParaPreparo());

        verify(ingredienteRepository).findAllByIdInForUpdate(List.of(1L, 2L));
        ArgumentCaptor<MovimentacaoEstoque> captor = ArgumentCaptor.forClass(MovimentacaoEstoque.class);
        verify(movimentacaoEstoqueRepository, times(2)).save(captor.capture());

        List<MovimentacaoEstoque> movimentacoes = captor.getAllValues();
        assertEquals(TipoMovimentacao.PREPARO, movimentacoes.get(0).getTipo());
        assertEquals(new BigDecimal("3.000"), movimentacoes.get(0).getQuantidade());
        assertEquals("Preparo de 3x X-Burger FichaChef", movimentacoes.get(0).getObservacao());
        assertEquals(new BigDecimal("0.450"), movimentacoes.get(1).getQuantidade());
        assertEquals(new BigDecimal("1.000"), movimentacoes.get(1).getSaldoAnterior());
        assertEquals(new BigDecimal("0.550"), movimentacoes.get(1).getSaldoPosterior());
    }

    @Test
    void prepararPratoSemSaldoEmUmInsumoNaoDeveAlterarNenhumIngrediente() {
        Ingrediente pao = criarIngrediente(1L, "Pão de Brioche", UnidadeMedida.UN, "10.000");
        Ingrediente carne = criarIngrediente(2L, "Carne Bovina", UnidadeMedida.KG, "0.200");
        Receita burger = criarReceitaComItens(10L, "X-Burger FichaChef", "28.00", List.of(
                criarItem(100L, pao, "1.000"),
                criarItem(101L, carne, "0.150")
        ));

        when(receitaRepository.existsById(10L)).thenReturn(true);
        when(itemReceitaRepository.findIngredienteIdsByReceitaIdOrderByIngredienteIdAsc(10L))
                .thenReturn(List.of(1L, 2L));
        when(ingredienteRepository.findAllByIdInForUpdate(List.of(1L, 2L)))
                .thenReturn(List.of(pao, carne));
        when(receitaRepository.findWithItensById(10L)).thenReturn(Optional.of(burger));

        RegraNegocioException ex = assertThrows(
                RegraNegocioException.class,
                () -> receitaService.prepararPrato(10L, new PrepararPratoRequestDTO(2))
        );

        assertTrue(ex.getMessage().contains("Carne Bovina"));
        // Garante atomicidade ("tudo ou nada"): o pão também permanece intacto
        assertEquals(new BigDecimal("10.000"), pao.getSaldoEstoque());
        assertEquals(new BigDecimal("0.200"), carne.getSaldoEstoque());
        verify(ingredienteRepository, never()).save(any());
        verify(movimentacaoEstoqueRepository, never()).save(any());
    }

    @Test
    void excluirDeveDesvincularMovimentacoesAntesDeRemoverReceita() {
        Receita receita = new Receita();
        receita.setId(10L);
        when(receitaRepository.existsById(10L)).thenReturn(true);
        when(receitaRepository.findById(10L)).thenReturn(Optional.of(receita));

        receitaService.excluir(10L);

        verify(movimentacaoEstoqueRepository).desvincularReceita(10L);
        verify(receitaRepository).delete(receita);
        verify(receitaRepository).flush();
    }

    @Test
    void prepararPratoInexistenteDeveLancarRecursoNaoEncontrado() {
        when(receitaRepository.existsById(999L)).thenReturn(false);

        assertThrows(
                RecursoNaoEncontradoException.class,
                () -> receitaService.prepararPrato(999L, new PrepararPratoRequestDTO(1))
        );
    }

    private Ingrediente criarIngrediente(Long id, String nome, UnidadeMedida unidade, String saldo) {
        Ingrediente ing = new Ingrediente();
        ing.setId(id);
        ing.setNome(nome);
        ing.setUnidadeMedida(unidade);
        ing.setSaldoEstoque(new BigDecimal(saldo));
        ing.setEstoqueMinimo(BigDecimal.ONE);
        return ing;
    }

    private ItemReceita criarItem(Long id, Ingrediente ingrediente, String quantidade) {
        ItemReceita item = new ItemReceita();
        item.setId(id);
        item.setIngrediente(ingrediente);
        item.setQuantidade(new BigDecimal(quantidade));
        return item;
    }

    private Receita criarReceitaComItens(Long id, String nome, String preco, List<ItemReceita> itens) {
        Receita receita = new Receita();
        receita.setId(id);
        receita.setNome(nome);
        receita.setModoPreparo("Preparo padrão.");
        receita.setPrecoVenda(new BigDecimal(preco));
        for (ItemReceita item : itens) {
            receita.adicionarItem(item);
        }
        return receita;
    }
}
