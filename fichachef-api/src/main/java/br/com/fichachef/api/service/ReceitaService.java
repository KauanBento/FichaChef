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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ReceitaService {

    private final ReceitaRepository receitaRepository;
    private final IngredienteRepository ingredienteRepository;
    private final ItemReceitaRepository itemReceitaRepository;
    private final MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;

    public ReceitaService(
            ReceitaRepository receitaRepository,
            IngredienteRepository ingredienteRepository,
            ItemReceitaRepository itemReceitaRepository,
            MovimentacaoEstoqueRepository movimentacaoEstoqueRepository
    ) {
        this.receitaRepository = receitaRepository;
        this.ingredienteRepository = ingredienteRepository;
        this.itemReceitaRepository = itemReceitaRepository;
        this.movimentacaoEstoqueRepository = movimentacaoEstoqueRepository;
    }

    /**
     * Lista o cardápio (filtrado por nome ou completo, ordenado de A a Z)
     * já calculando se cada prato possui saldo suficiente de todos os seus insumos.
     */
    @Transactional(readOnly = true)
    public List<ReceitaResumoResponseDTO> listarTodas(String nome) {
        List<Receita> receitas = (nome != null && !nome.isBlank())
                ? receitaRepository.findByNomeContainingIgnoreCaseOrderByNomeAsc(nome.trim())
                : receitaRepository.findAllByOrderByNomeAsc();

        return receitas.stream()
                .map(receita -> ReceitaResumoResponseDTO.fromEntity(
                        receita,
                        calcularDisponibilidade(receita)
                ))
                .toList();
    }

    /**
     * Carrega a Ficha Técnica Completa da receita com seus itens e saldos atuais de estoque.
     */
    @Transactional(readOnly = true)
    public ReceitaDetalheResponseDTO buscarPorId(Long id) {
        Receita receita = buscarReceitaComItensPorId(id);
        return ReceitaDetalheResponseDTO.fromEntity(receita);
    }

    /**
     * Cadastra uma nova receita garantindo unicidade do nome e ausência de insumos repetidos.
     */
    @Transactional
    public ReceitaDetalheResponseDTO cadastrar(ReceitaRequestDTO dto) {
        String nomeNormalizado = dto.nome().trim();
        if (receitaRepository.existsByNomeIgnoreCase(nomeNormalizado)) {
            throw new ConflitoDadosException(
                    "Já existe uma receita cadastrada com o nome \"" + nomeNormalizado + "\"."
            );
        }

        validarDuplicidadeDeIngredientes(dto.itens());

        Receita receita = new Receita();
        receita.setNome(nomeNormalizado);
        receita.setModoPreparo(dto.modoPreparo().trim());
        receita.setPrecoVenda(dto.precoVenda());

        adicionarItensNaReceita(receita, dto.itens());

        Receita salva = receitaRepository.saveAndFlush(receita);
        return ReceitaDetalheResponseDTO.fromEntity(salva);
    }

    /**
     * Atualiza dados e composição da receita validando unicidade de nome e insumos.
     * O flush() após limpar os itens antigos garante que o Hibernate execute os DELETEs antes
     * dos novos INSERTs, evitando colisão com a constraint uk_itens_receita_receita_ingrediente.
     */
    @Transactional
    public ReceitaDetalheResponseDTO atualizar(Long id, ReceitaRequestDTO dto) {
        String nomeNormalizado = dto.nome().trim();
        validarDuplicidadeDeIngredientes(dto.itens());

        Receita receita = buscarReceitaComItensPorId(id);
        if (receitaRepository.existsByNomeIgnoreCaseAndIdNot(nomeNormalizado, id)) {
            throw new ConflitoDadosException(
                    "Já existe outra receita cadastrada com o nome \"" + nomeNormalizado + "\"."
            );
        }

        receita.setNome(nomeNormalizado);
        receita.setModoPreparo(dto.modoPreparo().trim());
        receita.setPrecoVenda(dto.precoVenda());

        receita.getItens().clear();
        receitaRepository.saveAndFlush(receita);

        adicionarItensNaReceita(receita, dto.itens());

        Receita atualizada = receitaRepository.saveAndFlush(receita);
        return ReceitaDetalheResponseDTO.fromEntity(atualizada);
    }

    /**
     * Exclui a receita e seus vínculos em itens_receita (ON DELETE CASCADE),
     * preservando os ingredientes no catálogo e o histórico (receita_id vira NULL).
     */
    @Transactional
    public void excluir(Long id) {
        if (!receitaRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException(
                    "Receita não encontrada com o ID " + id + "."
            );
        }
        movimentacaoEstoqueRepository.desvincularReceita(id);
        Receita receita = receitaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Receita não encontrada com o ID " + id + "."
                ));
        receitaRepository.delete(receita);
        receitaRepository.flush();
    }

    /**
     * Executa o preparo de N porções de um prato em transação atômica ("tudo ou nada")
     * protegida contra concorrência via lock pessimista (SELECT ... FOR UPDATE em ordem de ID):
     * - Etapa 0: bloqueia os ingredientes envolvidos antes de carregar seus saldos no contexto JPA;
     * - Etapa 1: pré-valida todos os insumos sem gravar nenhuma alteração em caso de falta;
     * - Etapa 2: desconta os saldos e grava a trilha de auditoria em movimentacoes_estoque.
     */
    @Transactional
    public ReceitaDetalheResponseDTO prepararPrato(Long receitaId, PrepararPratoRequestDTO dto) {
        if (!receitaRepository.existsById(receitaId)) {
            throw new RecursoNaoEncontradoException("Receita não encontrada com o ID " + receitaId + ".");
        }

        // Etapa 0: adquire lock pessimista nos ingredientes em ordem determinística de ID (evita deadlocks e lost updates)
        List<Long> ingredienteIds = itemReceitaRepository
                .findIngredienteIdsByReceitaIdOrderByIngredienteIdAsc(receitaId);
        if (!ingredienteIds.isEmpty()) {
            ingredienteRepository.findAllByIdInForUpdate(ingredienteIds);
        }

        Receita receita = buscarReceitaComItensPorId(receitaId);

        if (receita.getItens().isEmpty()) {
            throw new RegraNegocioException(
                    "A receita \"" + receita.getNome() + "\" não possui ingredientes cadastrados."
            );
        }

        BigDecimal porcoes = BigDecimal.valueOf(dto.quantidadePorcoes());

        // Etapa 1: pré-validação completa de todos os insumos (nenhum registro é alterado se faltar algo)
        List<String> insumosInsuficientes = new ArrayList<>();
        for (ItemReceita item : receita.getItens()) {
            Ingrediente ingrediente = item.getIngrediente();
            BigDecimal quantidadeNecessaria = item.getQuantidade().multiply(porcoes);
            BigDecimal saldoDisponivel = ingrediente.getSaldoEstoque();

            if (saldoDisponivel.compareTo(quantidadeNecessaria) < 0) {
                insumosInsuficientes.add(String.format(
                        "%s (necessário: %s %s, disponível: %s %s)",
                        ingrediente.getNome(),
                        quantidadeNecessaria.stripTrailingZeros().toPlainString(),
                        ingrediente.getUnidadeMedida(),
                        saldoDisponivel.stripTrailingZeros().toPlainString(),
                        ingrediente.getUnidadeMedida()
                ));
            }
        }

        if (!insumosInsuficientes.isEmpty()) {
            throw new RegraNegocioException(
                    "Estoque insuficiente para preparar " + dto.quantidadePorcoes() + "x "
                            + receita.getNome() + ": " + String.join("; ", insumosInsuficientes) + "."
            );
        }

        // Etapa 2: baixa atômica de estoque e registro de auditoria do tipo PREPARO
        String observacao = "Preparo de " + dto.quantidadePorcoes() + "x " + receita.getNome();

        for (ItemReceita item : receita.getItens()) {
            Ingrediente ingrediente = item.getIngrediente();
            BigDecimal quantidadeNecessaria = item.getQuantidade().multiply(porcoes);
            BigDecimal saldoAnterior = ingrediente.getSaldoEstoque();
            BigDecimal saldoPosterior = saldoAnterior.subtract(quantidadeNecessaria);

            ingrediente.setSaldoEstoque(saldoPosterior);
            ingredienteRepository.save(ingrediente);

            MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
            movimentacao.setIngrediente(ingrediente);
            movimentacao.setReceita(receita);
            movimentacao.setTipo(TipoMovimentacao.PREPARO);
            // Quantidade sempre positiva para PREPARO conforme constraint chk_movimentacoes_quantidade
            movimentacao.setQuantidade(quantidadeNecessaria);
            movimentacao.setSaldoAnterior(saldoAnterior);
            movimentacao.setSaldoPosterior(saldoPosterior);
            movimentacao.setObservacao(observacao);
            movimentacaoEstoqueRepository.save(movimentacao);
        }

        return ReceitaDetalheResponseDTO.fromEntity(receita);
    }

    private Receita buscarReceitaComItensPorId(Long id) {
        return receitaRepository.findWithItensById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Receita não encontrada com o ID " + id + "."
                ));
    }

    private boolean calcularDisponibilidade(Receita receita) {
        return !receita.getItens().isEmpty()
                && receita.getItens().stream().allMatch(item ->
                        item.getIngrediente().getSaldoEstoque().compareTo(item.getQuantidade()) >= 0
                );
    }

    private void validarDuplicidadeDeIngredientes(List<ItemReceitaRequestDTO> itens) {
        Set<Long> idsProcessados = new HashSet<>();
        for (ItemReceitaRequestDTO item : itens) {
            if (!idsProcessados.add(item.ingredienteId())) {
                throw new ConflitoDadosException(
                        "Não é permitido adicionar o mesmo ingrediente mais de uma vez na mesma receita."
                );
            }
        }
    }

    private void adicionarItensNaReceita(Receita receita, List<ItemReceitaRequestDTO> itensDto) {
        for (ItemReceitaRequestDTO itemDto : itensDto) {
            Ingrediente ingrediente = ingredienteRepository.findById(itemDto.ingredienteId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException(
                            "Ingrediente não encontrado com o ID " + itemDto.ingredienteId() + "."
                    ));

            ItemReceita item = new ItemReceita();
            item.setIngrediente(ingrediente);
            item.setQuantidade(itemDto.quantidade());
            receita.adicionarItem(item);
        }
    }
}
