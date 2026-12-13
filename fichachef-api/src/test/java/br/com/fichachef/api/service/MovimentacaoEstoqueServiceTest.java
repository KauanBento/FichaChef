package br.com.fichachef.api.service;

import br.com.fichachef.api.dto.movimentacao.MovimentacaoRequestDTO;
import br.com.fichachef.api.dto.movimentacao.MovimentacaoResponseDTO;
import br.com.fichachef.api.exception.RecursoNaoEncontradoException;
import br.com.fichachef.api.exception.RegraNegocioException;
import br.com.fichachef.api.repository.IngredienteRepository;
import br.com.fichachef.api.repository.MovimentacaoEstoqueRepository;
import br.com.fichachef.model.Ingrediente;
import br.com.fichachef.model.MovimentacaoEstoque;
import br.com.fichachef.model.enums.TipoMovimentacao;
import br.com.fichachef.model.enums.UnidadeMedida;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovimentacaoEstoqueServiceTest {

    @Mock
    private MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;

    @Mock
    private IngredienteRepository ingredienteRepository;

    @InjectMocks
    private MovimentacaoEstoqueService movimentacaoEstoqueService;

    @Test
    void listarHistoricoComIngredienteInexistenteDeveLancar404() {
        when(ingredienteRepository.existsById(99L)).thenReturn(false);

        assertThrows(
                RecursoNaoEncontradoException.class,
                () -> movimentacaoEstoqueService.listarHistorico(99L)
        );
    }

    @Test
    void listarHistoricoGeralDeveRetornarListaConvertida() {
        Ingrediente carne = criarIngrediente(2L, "Carne Bovina", "5.000");
        MovimentacaoEstoque mov = new MovimentacaoEstoque();
        mov.setId(1L);
        mov.setIngrediente(carne);
        mov.setTipo(TipoMovimentacao.ENTRADA);
        mov.setQuantidade(new BigDecimal("2.000"));
        mov.setSaldoAnterior(new BigDecimal("3.000"));
        mov.setSaldoPosterior(new BigDecimal("5.000"));

        when(movimentacaoEstoqueRepository.findAllByOrderByDataMovimentacaoDesc()).thenReturn(List.of(mov));

        List<MovimentacaoResponseDTO> lista = movimentacaoEstoqueService.listarHistorico(null);

        assertEquals(1, lista.size());
        assertEquals("Carne Bovina", lista.getFirst().nomeIngrediente());
    }

    @Test
    void registrarMovimentacaoTipoPreparoDeveLancarRegraNegocio() {
        MovimentacaoRequestDTO dto = new MovimentacaoRequestDTO(
                1L,
                TipoMovimentacao.PREPARO,
                BigDecimal.ONE,
                null
        );

        assertThrows(
                RegraNegocioException.class,
                () -> movimentacaoEstoqueService.registrarMovimentacao(dto)
        );
        verify(ingredienteRepository, never()).findByIdForUpdate(any());
    }

    @Test
    void registrarEntradaDeveSomarSaldoENormalizarObservacaoEmBrancoParaNull() {
        Ingrediente carne = criarIngrediente(2L, "Carne Bovina", "3.000");
        MovimentacaoRequestDTO dto = new MovimentacaoRequestDTO(
                2L,
                TipoMovimentacao.ENTRADA,
                new BigDecimal("2.500"),
                "   "
        );

        when(ingredienteRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(carne));
        when(movimentacaoEstoqueRepository.saveAndFlush(any(MovimentacaoEstoque.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        MovimentacaoResponseDTO resposta = movimentacaoEstoqueService.registrarMovimentacao(dto);

        assertEquals(new BigDecimal("5.500"), carne.getSaldoEstoque());
        assertEquals(new BigDecimal("3.000"), resposta.saldoAnterior());
        assertEquals(new BigDecimal("5.500"), resposta.saldoPosterior());
        assertNull(resposta.observacao());
    }

    @Test
    void registrarSaidaComSaldoInsuficienteDeveLancarRegraNegocio() {
        Ingrediente carne = criarIngrediente(2L, "Carne Bovina", "1.000");
        MovimentacaoRequestDTO dto = new MovimentacaoRequestDTO(
                2L,
                TipoMovimentacao.SAIDA,
                new BigDecimal("1.500"),
                "Perda"
        );
        when(ingredienteRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(carne));

        assertThrows(
                RegraNegocioException.class,
                () -> movimentacaoEstoqueService.registrarMovimentacao(dto)
        );
        verify(movimentacaoEstoqueRepository, never()).save(any());
    }

    @Test
    void registrarAjusteNegativoValidoDeveReduzirSaldo() {
        Ingrediente carne = criarIngrediente(2L, "Carne Bovina", "4.000");
        MovimentacaoRequestDTO dto = new MovimentacaoRequestDTO(
                2L,
                TipoMovimentacao.AJUSTE,
                new BigDecimal("-0.750"),
                "Inventário mensal"
        );

        when(ingredienteRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(carne));
        when(movimentacaoEstoqueRepository.saveAndFlush(any(MovimentacaoEstoque.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        MovimentacaoResponseDTO resposta = movimentacaoEstoqueService.registrarMovimentacao(dto);

        assertEquals(new BigDecimal("3.250"), resposta.saldoPosterior());
        assertEquals(new BigDecimal("-0.750"), resposta.quantidade());
        assertEquals("Inventário mensal", resposta.observacao());
    }

    @Test
    void registrarAjusteComZeroOuSaldoResultanteNegativoDeveLancarRegraNegocio() {
        Ingrediente carne = criarIngrediente(2L, "Carne Bovina", "1.000");
        when(ingredienteRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(carne));

        assertThrows(
                RegraNegocioException.class,
                () -> movimentacaoEstoqueService.registrarMovimentacao(
                        new MovimentacaoRequestDTO(2L, TipoMovimentacao.AJUSTE, BigDecimal.ZERO, null)
                )
        );
        assertThrows(
                RegraNegocioException.class,
                () -> movimentacaoEstoqueService.registrarMovimentacao(
                        new MovimentacaoRequestDTO(2L, TipoMovimentacao.AJUSTE, new BigDecimal("-2.000"), null)
                )
        );
    }

    private Ingrediente criarIngrediente(Long id, String nome, String saldo) {
        Ingrediente ing = new Ingrediente();
        ing.setId(id);
        ing.setNome(nome);
        ing.setUnidadeMedida(UnidadeMedida.KG);
        ing.setSaldoEstoque(new BigDecimal(saldo));
        ing.setEstoqueMinimo(BigDecimal.ONE);
        return ing;
    }
}
