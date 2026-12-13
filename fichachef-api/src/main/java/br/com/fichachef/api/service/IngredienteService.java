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
import br.com.fichachef.model.enums.TipoMovimentacao;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class IngredienteService {

    private final IngredienteRepository ingredienteRepository;
    private final ItemReceitaRepository itemReceitaRepository;
    private final MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;

    public IngredienteService(
            IngredienteRepository ingredienteRepository,
            ItemReceitaRepository itemReceitaRepository,
            MovimentacaoEstoqueRepository movimentacaoEstoqueRepository
    ) {
        this.ingredienteRepository = ingredienteRepository;
        this.itemReceitaRepository = itemReceitaRepository;
        this.movimentacaoEstoqueRepository = movimentacaoEstoqueRepository;
    }

    /**
     * Lista todos os ingredientes ordenados de A a Z, ou filtra por trecho do nome.
     */
    @Transactional(readOnly = true)
    public List<IngredienteResponseDTO> listarTodos(String nome) {
        List<Ingrediente> ingredientes = (nome != null && !nome.isBlank())
                ? ingredienteRepository.findByNomeContainingIgnoreCaseOrderByNomeAsc(nome.trim())
                : ingredienteRepository.findAllByOrderByNomeAsc();

        return ingredientes.stream()
                .map(IngredienteResponseDTO::fromEntity)
                .toList();
    }

    /**
     * Busca os detalhes completos de um ingrediente junto com as receitas que o utilizam.
     */
    @Transactional(readOnly = true)
    public IngredienteDetalheResponseDTO buscarPorId(Long id) {
        Ingrediente ingrediente = buscarEntidadePorId(id);
        List<ItemReceita> itensVinculados = itemReceitaRepository.findByIngredienteId(id);
        return IngredienteDetalheResponseDTO.fromEntity(ingrediente, itensVinculados);
    }

    /**
     * Cadastra um novo ingrediente garantindo unicidade do nome.
     * Se houver saldo inicial positivo, gera automaticamente uma movimentação de ENTRADA para auditoria.
     */
    @Transactional
    public IngredienteResponseDTO cadastrar(IngredienteRequestDTO dto) {
        String nomeNormalizado = dto.nome().trim();
        if (ingredienteRepository.existsByNomeIgnoreCase(nomeNormalizado)) {
            throw new ConflitoDadosException(
                    "Já existe um ingrediente cadastrado com o nome \"" + nomeNormalizado + "\"."
            );
        }

        BigDecimal saldoInicial = dto.saldoInicial() != null ? dto.saldoInicial() : BigDecimal.ZERO;

        Ingrediente ingrediente = new Ingrediente();
        ingrediente.setNome(nomeNormalizado);
        ingrediente.setUnidadeMedida(dto.unidadeMedida());
        ingrediente.setSaldoEstoque(saldoInicial);
        ingrediente.setEstoqueMinimo(dto.estoqueMinimo());

        Ingrediente salvo = ingredienteRepository.saveAndFlush(ingrediente);

        // Registra a entrada inicial apenas quando o saldo inicial for estritamente maior que zero
        // (respeita a constraint chk_movimentacoes_quantidade do MySQL)
        if (saldoInicial.compareTo(BigDecimal.ZERO) > 0) {
            MovimentacaoEstoque entradaInicial = new MovimentacaoEstoque();
            entradaInicial.setIngrediente(salvo);
            entradaInicial.setReceita(null);
            entradaInicial.setTipo(TipoMovimentacao.ENTRADA);
            entradaInicial.setQuantidade(saldoInicial);
            entradaInicial.setSaldoAnterior(BigDecimal.ZERO);
            entradaInicial.setSaldoPosterior(saldoInicial);
            entradaInicial.setObservacao("Saldo inicial no cadastro");
            movimentacaoEstoqueRepository.save(entradaInicial);
        }

        return IngredienteResponseDTO.fromEntity(salvo);
    }

    /**
     * Atualiza apenas os dados cadastrais do ingrediente (nome, unidade e estoque mínimo).
     * Alterações de saldo devem ocorrer exclusivamente via movimentações de estoque ou preparo.
     */
    @Transactional
    public IngredienteResponseDTO atualizar(Long id, IngredienteRequestDTO dto) {
        Ingrediente ingrediente = buscarEntidadePorId(id);
        String nomeNormalizado = dto.nome().trim();

        if (ingredienteRepository.existsByNomeIgnoreCaseAndIdNot(nomeNormalizado, id)) {
            throw new ConflitoDadosException(
                    "Já existe outro ingrediente cadastrado com o nome \"" + nomeNormalizado + "\"."
            );
        }

        ingrediente.setNome(nomeNormalizado);
        ingrediente.setUnidadeMedida(dto.unidadeMedida());
        ingrediente.setEstoqueMinimo(dto.estoqueMinimo());

        Ingrediente atualizado = ingredienteRepository.saveAndFlush(ingrediente);
        return IngredienteResponseDTO.fromEntity(atualizado);
    }

    /**
     * Exclui um ingrediente caso não esteja vinculado a nenhuma receita nem possua histórico
     * de movimentações (protegido tanto na regra de negócio quanto pelas FKs ON DELETE RESTRICT).
     */
    @Transactional
    public void excluir(Long id) {
        Ingrediente ingrediente = buscarEntidadePorId(id);

        if (itemReceitaRepository.existsByIngredienteId(id)) {
            String nomesReceitas = itemReceitaRepository.findByIngredienteId(id).stream()
                    .map(item -> item.getReceita().getNome())
                    .distinct()
                    .collect(Collectors.joining(", "));

            throw new ConflitoDadosException(
                    "Não é possível excluir: ingrediente utilizado na(s) receita(s): " + nomesReceitas + "."
            );
        }

        if (movimentacaoEstoqueRepository.existsByIngredienteId(id)) {
            throw new ConflitoDadosException(
                    "Não é possível excluir: o ingrediente \"" + ingrediente.getNome()
                            + "\" possui histórico de movimentações de estoque registrado."
            );
        }

        try {
            ingredienteRepository.delete(ingrediente);
            // Força o DELETE ainda dentro do bloco try/catch para capturar eventual conflito de FK
            ingredienteRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ConflitoDadosException(
                    "Não é possível excluir: o ingrediente \"" + ingrediente.getNome()
                            + "\" possui registros vinculados no histórico de movimentações."
            );
        }
    }

    private Ingrediente buscarEntidadePorId(Long id) {
        return ingredienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Ingrediente não encontrado com o ID " + id + "."
                ));
    }
}
