package br.com.fichachef.api.service;

import br.com.fichachef.api.dto.ingrediente.IngredienteDetalheResponseDTO;
import br.com.fichachef.api.dto.ingrediente.IngredienteRequestDTO;
import br.com.fichachef.api.dto.ingrediente.IngredienteResponseDTO;
import br.com.fichachef.api.exception.ConflitoDadosException;
import br.com.fichachef.api.exception.RecursoNaoEncontradoException;
import br.com.fichachef.api.repository.IngredienteRepository;
import br.com.fichachef.api.repository.ItemReceitaRepository;
import br.com.fichachef.api.repository.MovimentacaoEstoqueRepository;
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
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IngredienteServiceTest {

    @Mock
    private IngredienteRepository ingredienteRepository;

    @Mock
    private ItemReceitaRepository itemReceitaRepository;

    @Mock
    private MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;

    @InjectMocks
    private IngredienteService ingredienteService;

    @Test
    void listarTodosDeveFiltrarPorNomeQuandoInformado() {
        Ingrediente carne = criarIngrediente(1L, "Carne Bovina", UnidadeMedida.KG, "5.000", "1.000");
        when(ingredienteRepository.findByNomeContainingIgnoreCaseOrderByNomeAsc("carne"))
                .thenReturn(List.of(carne));

        List<IngredienteResponseDTO> resultado = ingredienteService.listarTodos("  carne  ");

        assertEquals(1, resultado.size());
        assertEquals("Carne Bovina", resultado.getFirst().nome());
        assertFalse(resultado.getFirst().estoqueBaixo());
    }

    @Test
    void buscarPorIdDeveRetornarReceitasVinculadas() {
        Ingrediente queijo = criarIngrediente(3L, "Queijo Cheddar", UnidadeMedida.KG, "0.200", "0.500");
        Receita burger = new Receita();
        burger.setId(10L);
        burger.setNome("X-Burger FichaChef");

        ItemReceita item = new ItemReceita();
        item.setIngrediente(queijo);
        item.setReceita(burger);
        item.setQuantidade(new BigDecimal("0.040"));

        when(ingredienteRepository.findById(3L)).thenReturn(Optional.of(queijo));
        when(itemReceitaRepository.findByIngredienteId(3L)).thenReturn(List.of(item));

        IngredienteDetalheResponseDTO detalhe = ingredienteService.buscarPorId(3L);

        assertEquals(3L, detalhe.id());
        assertTrue(detalhe.estoqueBaixo());
        assertEquals(1, detalhe.receitasQueUtilizam().size());
        assertEquals("X-Burger FichaChef", detalhe.receitasQueUtilizam().getFirst().nomeReceita());
    }

    @Test
    void cadastrarComSaldoInicialPositivoDeveGerarMovimentacaoDeEntrada() {
        IngredienteRequestDTO dto = new IngredienteRequestDTO(
                "  Pão de Brioche  ",
                UnidadeMedida.UN,
                new BigDecimal("20"),
                new BigDecimal("5")
        );

        when(ingredienteRepository.existsByNomeIgnoreCase("Pão de Brioche")).thenReturn(false);
        when(ingredienteRepository.saveAndFlush(any(Ingrediente.class))).thenAnswer(inv -> {
            Ingrediente entidade = inv.getArgument(0);
            entidade.setId(1L);
            return entidade;
        });

        IngredienteResponseDTO resposta = ingredienteService.cadastrar(dto);

        assertEquals(1L, resposta.id());
        assertEquals("Pão de Brioche", resposta.nome());
        assertEquals(new BigDecimal("20"), resposta.saldoEstoque());

        ArgumentCaptor<MovimentacaoEstoque> captor = ArgumentCaptor.forClass(MovimentacaoEstoque.class);
        verify(movimentacaoEstoqueRepository).save(captor.capture());
        MovimentacaoEstoque mov = captor.getValue();
        assertEquals(TipoMovimentacao.ENTRADA, mov.getTipo());
        assertNull(mov.getReceita());
        assertEquals(BigDecimal.ZERO, mov.getSaldoAnterior());
        assertEquals(new BigDecimal("20"), mov.getSaldoPosterior());
        assertEquals("Saldo inicial no cadastro", mov.getObservacao());
    }

    @Test
    void cadastrarComSaldoInicialZeroOuNuloNaoDeveGerarMovimentacao() {
        IngredienteRequestDTO dto = new IngredienteRequestDTO(
                "Sal",
                UnidadeMedida.KG,
                null,
                new BigDecimal("1")
        );

        when(ingredienteRepository.existsByNomeIgnoreCase("Sal")).thenReturn(false);
        when(ingredienteRepository.saveAndFlush(any(Ingrediente.class))).thenAnswer(inv -> inv.getArgument(0));

        IngredienteResponseDTO resposta = ingredienteService.cadastrar(dto);

        assertEquals(BigDecimal.ZERO, resposta.saldoEstoque());
        verify(movimentacaoEstoqueRepository, never()).save(any());
    }

    @Test
    void cadastrarComNomeDuplicadoDeveLancarConflito() {
        IngredienteRequestDTO dto = new IngredienteRequestDTO(
                "Carne Bovina",
                UnidadeMedida.KG,
                BigDecimal.ONE,
                BigDecimal.ONE
        );
        when(ingredienteRepository.existsByNomeIgnoreCase("Carne Bovina")).thenReturn(true);

        assertThrows(ConflitoDadosException.class, () -> ingredienteService.cadastrar(dto));
        verify(ingredienteRepository, never()).save(any());
    }

    @Test
    void atualizarNaoDeveAlterarSaldoEstoqueExistente() {
        Ingrediente existente = criarIngrediente(2L, "Carne", UnidadeMedida.KG, "8.500", "2.000");
        IngredienteRequestDTO dto = new IngredienteRequestDTO(
                "Carne Bovina Premium",
                UnidadeMedida.KG,
                new BigDecimal("999.000"),
                new BigDecimal("3.000")
        );

        when(ingredienteRepository.findById(2L)).thenReturn(Optional.of(existente));
        when(ingredienteRepository.existsByNomeIgnoreCaseAndIdNot("Carne Bovina Premium", 2L)).thenReturn(false);
        when(ingredienteRepository.saveAndFlush(existente)).thenReturn(existente);

        IngredienteResponseDTO atualizado = ingredienteService.atualizar(2L, dto);

        assertEquals("Carne Bovina Premium", atualizado.nome());
        assertEquals(new BigDecimal("8.500"), atualizado.saldoEstoque());
        assertEquals(new BigDecimal("3.000"), atualizado.estoqueMinimo());
    }

    @Test
    void excluirIngredienteUsadoEmReceitaDeveLancarConflitoComNomeDasReceitas() {
        Ingrediente carne = criarIngrediente(2L, "Carne Bovina", UnidadeMedida.KG, "5.000", "1.000");
        Receita receita = new Receita();
        receita.setNome("X-Burger FichaChef");
        ItemReceita item = new ItemReceita();
        item.setReceita(receita);

        when(ingredienteRepository.findById(2L)).thenReturn(Optional.of(carne));
        when(itemReceitaRepository.existsByIngredienteId(2L)).thenReturn(true);
        when(itemReceitaRepository.findByIngredienteId(2L)).thenReturn(List.of(item));

        ConflitoDadosException ex = assertThrows(
                ConflitoDadosException.class,
                () -> ingredienteService.excluir(2L)
        );
        assertTrue(ex.getMessage().contains("X-Burger FichaChef"));
        verify(ingredienteRepository, never()).delete(any());
    }

    @Test
    void excluirIngredienteComHistoricoDeveLancarConflito() {
        Ingrediente sal = criarIngrediente(5L, "Sal", UnidadeMedida.KG, "1.000", "0.500");

        when(ingredienteRepository.findById(5L)).thenReturn(Optional.of(sal));
        when(itemReceitaRepository.existsByIngredienteId(5L)).thenReturn(false);
        when(movimentacaoEstoqueRepository.existsByIngredienteId(5L)).thenReturn(true);

        assertThrows(ConflitoDadosException.class, () -> ingredienteService.excluir(5L));
        verify(ingredienteRepository, never()).delete(any());
    }

    @Test
    void excluirDeveConverterDataIntegrityViolationEmConflito() {
        Ingrediente sal = criarIngrediente(5L, "Sal", UnidadeMedida.KG, "0.000", "0.500");

        when(ingredienteRepository.findById(5L)).thenReturn(Optional.of(sal));
        when(itemReceitaRepository.existsByIngredienteId(5L)).thenReturn(false);
        when(movimentacaoEstoqueRepository.existsByIngredienteId(5L)).thenReturn(false);
        doThrow(new DataIntegrityViolationException("FK constraint")).when(ingredienteRepository).flush();

        assertThrows(ConflitoDadosException.class, () -> ingredienteService.excluir(5L));
    }

    @Test
    void buscarPorIdInexistenteDeveLancarRecursoNaoEncontrado() {
        when(ingredienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> ingredienteService.buscarPorId(99L));
    }

    private Ingrediente criarIngrediente(
            Long id,
            String nome,
            UnidadeMedida unidade,
            String saldo,
            String minimo
    ) {
        Ingrediente ingrediente = new Ingrediente();
        ingrediente.setId(id);
        ingrediente.setNome(nome);
        ingrediente.setUnidadeMedida(unidade);
        ingrediente.setSaldoEstoque(new BigDecimal(saldo));
        ingrediente.setEstoqueMinimo(new BigDecimal(minimo));
        return ingrediente;
    }
}
