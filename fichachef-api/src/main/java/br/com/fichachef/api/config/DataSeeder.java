package br.com.fichachef.api.config;

import br.com.fichachef.api.dto.ingrediente.IngredienteRequestDTO;
import br.com.fichachef.api.dto.ingrediente.IngredienteResponseDTO;
import br.com.fichachef.api.dto.movimentacao.MovimentacaoRequestDTO;
import br.com.fichachef.api.dto.receita.ItemReceitaRequestDTO;
import br.com.fichachef.api.dto.receita.PrepararPratoRequestDTO;
import br.com.fichachef.api.dto.receita.ReceitaDetalheResponseDTO;
import br.com.fichachef.api.dto.receita.ReceitaRequestDTO;
import br.com.fichachef.api.repository.IngredienteRepository;
import br.com.fichachef.api.repository.ReceitaRepository;
import br.com.fichachef.api.service.IngredienteService;
import br.com.fichachef.api.service.MovimentacaoEstoqueService;
import br.com.fichachef.api.service.ReceitaService;
import br.com.fichachef.model.enums.TipoMovimentacao;
import br.com.fichachef.model.enums.UnidadeMedida;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Popula automaticamente o banco de dados na primeira execução da aplicação quando estiver vazio.
 * - Mantém as migrations do Flyway focadas exclusivamente em DDL (estrutura do schema).
 * - É idempotente: se já houver ingredientes ou receitas cadastrados, não duplica nenhum dado.
 * - Desativado automaticamente no perfil "test" (@Profile("!test")) e configurável via app.seed.enabled.
 */
@Component
@Profile("!test")
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(DataSeeder.class);

    private final IngredienteRepository ingredienteRepository;
    private final ReceitaRepository receitaRepository;
    private final IngredienteService ingredienteService;
    private final ReceitaService receitaService;
    private final MovimentacaoEstoqueService movimentacaoEstoqueService;

    public DataSeeder(
            IngredienteRepository ingredienteRepository,
            ReceitaRepository receitaRepository,
            IngredienteService ingredienteService,
            ReceitaService receitaService,
            MovimentacaoEstoqueService movimentacaoEstoqueService
    ) {
        this.ingredienteRepository = ingredienteRepository;
        this.receitaRepository = receitaRepository;
        this.ingredienteService = ingredienteService;
        this.receitaService = receitaService;
        this.movimentacaoEstoqueService = movimentacaoEstoqueService;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (ingredienteRepository.count() > 0 || receitaRepository.count() > 0) {
            return;
        }

        LOGGER.info("Banco vazio detectado. Executando carga inicial de demonstração do FichaChef...");

        Map<String, Long> idsIngredientes = cadastrarIngredientesIniciais();
        Map<String, Long> idsReceitas = cadastrarReceitasIniciais(idsIngredientes);
        registrarMovimentacoesIniciais(idsIngredientes, idsReceitas);

        LOGGER.info(
                "Carga inicial concluída: {} ingredientes, {} receitas e histórico de demonstração criados.",
                idsIngredientes.size(),
                idsReceitas.size()
        );
    }

    private Map<String, Long> cadastrarIngredientesIniciais() {
        List<IngredienteRequestDTO> iniciais = List.of(
                new IngredienteRequestDTO("Arroz", UnidadeMedida.KG, new BigDecimal("20.000"), new BigDecimal("5.000")),
                new IngredienteRequestDTO("Pão de Brioche", UnidadeMedida.UN, new BigDecimal("24"), new BigDecimal("6")),
                new IngredienteRequestDTO("Carne Bovina Moída", UnidadeMedida.KG, new BigDecimal("4.500"), new BigDecimal("1.500")),
                new IngredienteRequestDTO("Queijo Cheddar", UnidadeMedida.KG, new BigDecimal("1.200"), new BigDecimal("0.400")),
                new IngredienteRequestDTO("Bacon Fatiado", UnidadeMedida.KG, new BigDecimal("0.350"), new BigDecimal("0.500")),
                new IngredienteRequestDTO("Filé de Frango", UnidadeMedida.KG, new BigDecimal("5.000"), new BigDecimal("1.500")),
                new IngredienteRequestDTO("Molho de Tomate Artesanal", UnidadeMedida.L, new BigDecimal("3.200"), new BigDecimal("1.000")),
                new IngredienteRequestDTO("Queijo Mussarela", UnidadeMedida.KG, new BigDecimal("2.400"), new BigDecimal("0.600")),
                new IngredienteRequestDTO("Arroz Arbório", UnidadeMedida.KG, new BigDecimal("0.120"), new BigDecimal("0.500")),
                new IngredienteRequestDTO("Cogumelo Paris Fresco", UnidadeMedida.KG, new BigDecimal("0.800"), new BigDecimal("0.300")),
                new IngredienteRequestDTO("Caldo de Legumes", UnidadeMedida.L, new BigDecimal("4.000"), new BigDecimal("1.000")),
                new IngredienteRequestDTO("Laranja Pera", UnidadeMedida.UN, new BigDecimal("30"), new BigDecimal("10")),
                new IngredienteRequestDTO("Batata Inglesa", UnidadeMedida.KG, new BigDecimal("8.000"), new BigDecimal("2.000")),
                new IngredienteRequestDTO("Azeite Extra Virgem", UnidadeMedida.ML, new BigDecimal("900"), new BigDecimal("250")),
                new IngredienteRequestDTO("Alho Fresco", UnidadeMedida.G, new BigDecimal("300"), new BigDecimal("100"))
        );

        Map<String, Long> mapa = new HashMap<>();
        for (IngredienteRequestDTO dto : iniciais) {
            IngredienteResponseDTO salvo = ingredienteService.cadastrar(dto);
            mapa.put(salvo.nome(), salvo.id());
        }
        return mapa;
    }

    private Map<String, Long> cadastrarReceitasIniciais(Map<String, Long> ing) {
        List<ReceitaRequestDTO> receitas = List.of(
                new ReceitaRequestDTO(
                        "X-Burger FichaChef",
                        """
                        1. Sele o pão de brioche na chapa com manteiga até dourar.
                        2. Grelhe o hambúrguer de carne bovina por 3 minutos de cada lado e derreta o queijo cheddar por cima.
                        3. Frite o bacon até ficar crocante e monte o sanduíche servindo imediatamente.""",
                        new BigDecimal("28.00"),
                        List.of(
                                new ItemReceitaRequestDTO(ing.get("Pão de Brioche"), new BigDecimal("1")),
                                new ItemReceitaRequestDTO(ing.get("Carne Bovina Moída"), new BigDecimal("0.150")),
                                new ItemReceitaRequestDTO(ing.get("Queijo Cheddar"), new BigDecimal("0.040")),
                                new ItemReceitaRequestDTO(ing.get("Bacon Fatiado"), new BigDecimal("0.030"))
                        )
                ),
                new ReceitaRequestDTO(
                        "Filé de Frango à Parmegiana",
                        """
                        1. Tempere e grelhe o filé de frango até dourar dos dois lados.
                        2. Cubra com molho de tomate artesanal e queijo mussarela e leve ao forno para gratinar.
                        3. Sirva acompanhado de arroz branco soltinho.""",
                        new BigDecimal("44.90"),
                        List.of(
                                new ItemReceitaRequestDTO(ing.get("Filé de Frango"), new BigDecimal("0.220")),
                                new ItemReceitaRequestDTO(ing.get("Molho de Tomate Artesanal"), new BigDecimal("0.150")),
                                new ItemReceitaRequestDTO(ing.get("Queijo Mussarela"), new BigDecimal("0.080")),
                                new ItemReceitaRequestDTO(ing.get("Arroz"), new BigDecimal("0.150"))
                        )
                ),
                new ReceitaRequestDTO(
                        "Risoto de Cogumelos Frescos",
                        """
                        1. Refogue o alho picado no azeite extra virgem e salteie os cogumelos fatiados.
                        2. Adicione o arroz arbório, sele os grãos e incorpore o caldo de legumes quente aos poucos mexendo sempre.
                        3. Finalize quando atingir ponto al dente e cremoso.""",
                        new BigDecimal("52.00"),
                        List.of(
                                new ItemReceitaRequestDTO(ing.get("Arroz Arbório"), new BigDecimal("0.180")),
                                new ItemReceitaRequestDTO(ing.get("Cogumelo Paris Fresco"), new BigDecimal("0.120")),
                                new ItemReceitaRequestDTO(ing.get("Caldo de Legumes"), new BigDecimal("0.400")),
                                new ItemReceitaRequestDTO(ing.get("Azeite Extra Virgem"), new BigDecimal("20")),
                                new ItemReceitaRequestDTO(ing.get("Alho Fresco"), new BigDecimal("10"))
                        )
                ),
                new ReceitaRequestDTO(
                        "Porção de Fritas Rústicas",
                        """
                        1. Corte as batatas inglesas em gomos com casca e pré-cozinhe por 5 minutos.
                        2. Tempere com azeite extra virgem e alho fresco picado.
                        3. Asse ou frite até ficarem douradas e crocantes por fora.""",
                        new BigDecimal("19.50"),
                        List.of(
                                new ItemReceitaRequestDTO(ing.get("Batata Inglesa"), new BigDecimal("0.350")),
                                new ItemReceitaRequestDTO(ing.get("Azeite Extra Virgem"), new BigDecimal("15")),
                                new ItemReceitaRequestDTO(ing.get("Alho Fresco"), new BigDecimal("8"))
                        )
                ),
                new ReceitaRequestDTO(
                        "Suco Natural de Laranja (400 ml)",
                        """
                        1. Higienize e corte as laranjas pera ao meio.
                        2. Esprema na hora sem adicionar água e sirva gelado.""",
                        new BigDecimal("12.00"),
                        List.of(
                                new ItemReceitaRequestDTO(ing.get("Laranja Pera"), new BigDecimal("4"))
                        )
                )
        );

        Map<String, Long> mapa = new HashMap<>();
        for (ReceitaRequestDTO dto : receitas) {
            ReceitaDetalheResponseDTO salva = receitaService.cadastrar(dto);
            mapa.put(salva.nome(), salva.id());
        }
        return mapa;
    }

    private void registrarMovimentacoesIniciais(Map<String, Long> ing, Map<String, Long> rec) {
        receitaService.prepararPrato(rec.get("X-Burger FichaChef"), new PrepararPratoRequestDTO(1));

        movimentacaoEstoqueService.registrarMovimentacao(new MovimentacaoRequestDTO(
                ing.get("Batata Inglesa"),
                TipoMovimentacao.AJUSTE,
                new BigDecimal("-0.250"),
                "Descarte de batatas avariadas na conferência"
        ));
    }
}
