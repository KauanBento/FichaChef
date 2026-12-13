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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class MovimentacaoEstoqueService {

    private final MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;
    private final IngredienteRepository ingredienteRepository;

    public MovimentacaoEstoqueService(
            MovimentacaoEstoqueRepository movimentacaoEstoqueRepository,
            IngredienteRepository ingredienteRepository
    ) {
        this.movimentacaoEstoqueRepository = movimentacaoEstoqueRepository;
        this.ingredienteRepository = ingredienteRepository;
    }

    /**
     * Retorna o histórico de movimentações (mais recentes primeiro), opcionalmente filtrado por ingrediente.
     */
    @Transactional(readOnly = true)
    public List<MovimentacaoResponseDTO> listarHistorico(Long ingredienteId) {
        if (ingredienteId != null && !ingredienteRepository.existsById(ingredienteId)) {
            throw new RecursoNaoEncontradoException(
                    "Ingrediente não encontrado com o ID " + ingredienteId + "."
            );
        }

        List<MovimentacaoEstoque> movimentacoes = (ingredienteId != null)
                ? movimentacaoEstoqueRepository.findByIngredienteIdOrderByDataMovimentacaoDesc(ingredienteId)
                : movimentacaoEstoqueRepository.findAllByOrderByDataMovimentacaoDesc();

        return movimentacoes.stream()
                .map(MovimentacaoResponseDTO::fromEntity)
                .toList();
    }

    /**
     * Registra movimentações manuais de ENTRADA, SAIDA ou AJUSTE, atualizando o saldo do ingrediente
     * de forma atômica e garantindo as constraints de sinal e saldo não negativo do MySQL.
     */
    @Transactional
    public MovimentacaoResponseDTO registrarMovimentacao(MovimentacaoRequestDTO dto) {
        if (dto.tipo() == TipoMovimentacao.PREPARO) {
            throw new RegraNegocioException(
                    "Movimentações do tipo PREPARO devem ser registradas pelo endpoint de preparo de receitas."
            );
        }

        // Adquire lock pessimista (SELECT ... FOR UPDATE) para evitar lost update com movimentações ou preparos simultâneos
        Ingrediente ingrediente = ingredienteRepository.findByIdForUpdate(dto.ingredienteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Ingrediente não encontrado com o ID " + dto.ingredienteId() + "."
                ));

        BigDecimal quantidade = dto.quantidade();
        BigDecimal saldoAnterior = ingrediente.getSaldoEstoque();
        BigDecimal saldoPosterior = calcularNovoSaldo(dto.tipo(), saldoAnterior, quantidade);

        ingrediente.setSaldoEstoque(saldoPosterior);
        ingredienteRepository.save(ingrediente);

        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
        movimentacao.setIngrediente(ingrediente);
        movimentacao.setReceita(null);
        movimentacao.setTipo(dto.tipo());
        movimentacao.setQuantidade(quantidade);
        movimentacao.setSaldoAnterior(saldoAnterior);
        movimentacao.setSaldoPosterior(saldoPosterior);
        String observacaoNormalizada = (dto.observacao() != null && !dto.observacao().isBlank())
                ? dto.observacao().trim()
                : null;
        movimentacao.setObservacao(observacaoNormalizada);

        MovimentacaoEstoque salva = movimentacaoEstoqueRepository.saveAndFlush(movimentacao);
        return MovimentacaoResponseDTO.fromEntity(salva);
    }

    /**
     * Valida a quantidade segundo o tipo de movimentação (alinhado à constraint chk_movimentacoes_quantidade)
     * e garante que o saldo final nunca fique negativo.
     */
    private BigDecimal calcularNovoSaldo(
            TipoMovimentacao tipo,
            BigDecimal saldoAnterior,
            BigDecimal quantidade
    ) {
        return switch (tipo) {
            case ENTRADA -> {
                if (quantidade.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new RegraNegocioException(
                            "A quantidade para movimentações de ENTRADA deve ser maior que zero."
                    );
                }
                yield saldoAnterior.add(quantidade);
            }
            case SAIDA -> {
                if (quantidade.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new RegraNegocioException(
                            "A quantidade para movimentações de SAIDA deve ser maior que zero."
                    );
                }
                BigDecimal novoSaldo = saldoAnterior.subtract(quantidade);
                if (novoSaldo.compareTo(BigDecimal.ZERO) < 0) {
                    throw new RegraNegocioException(
                            "Saldo insuficiente em estoque para realizar esta saída."
                    );
                }
                yield novoSaldo;
            }
            case AJUSTE -> {
                if (quantidade.compareTo(BigDecimal.ZERO) == 0) {
                    throw new RegraNegocioException(
                            "A quantidade de um AJUSTE deve ser diferente de zero (positiva ou negativa)."
                    );
                }
                BigDecimal novoSaldo = saldoAnterior.add(quantidade);
                if (novoSaldo.compareTo(BigDecimal.ZERO) < 0) {
                    throw new RegraNegocioException(
                            "O ajuste não pode deixar o saldo em estoque negativo."
                    );
                }
                yield novoSaldo;
            }
            case PREPARO -> throw new RegraNegocioException(
                    "Movimentações do tipo PREPARO devem ser registradas pelo endpoint de preparo de receitas."
            );
        };
    }
}
