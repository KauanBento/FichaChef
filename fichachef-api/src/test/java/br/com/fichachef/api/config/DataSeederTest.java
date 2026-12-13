package br.com.fichachef.api.config;

import br.com.fichachef.api.dto.receita.ReceitaResumoResponseDTO;
import br.com.fichachef.api.repository.IngredienteRepository;
import br.com.fichachef.api.repository.MovimentacaoEstoqueRepository;
import br.com.fichachef.api.repository.ReceitaRepository;
import br.com.fichachef.api.service.IngredienteService;
import br.com.fichachef.api.service.MovimentacaoEstoqueService;
import br.com.fichachef.api.service.ReceitaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class DataSeederTest {

    @Autowired
    private IngredienteRepository ingredienteRepository;

    @Autowired
    private ReceitaRepository receitaRepository;

    @Autowired
    private MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;

    @Autowired
    private IngredienteService ingredienteService;

    @Autowired
    private ReceitaService receitaService;

    @Autowired
    private MovimentacaoEstoqueService movimentacaoEstoqueService;

    @Test
    void devePopularBancoVazioUmaUnicaVezDeFormaIdempotente() {
        DataSeeder seeder = new DataSeeder(
                ingredienteRepository,
                receitaRepository,
                ingredienteService,
                receitaService,
                movimentacaoEstoqueService
        );

        // Primeira execução: popula todo o catálogo de demonstração
        seeder.run(null);

        assertEquals(15, ingredienteRepository.count());
        assertEquals(5, receitaRepository.count());
        long movimentacoesAposPrimeiraCarga = movimentacaoEstoqueRepository.count();
        assertTrue(movimentacoesAposPrimeiraCarga >= 20);

        List<ReceitaResumoResponseDTO> cardapio = receitaService.listarTodas(null);
        boolean risotoDisponivel = cardapio.stream()
                .filter(r -> r.nome().equals("Risoto de Cogumelos Frescos"))
                .findFirst()
                .orElseThrow()
                .disponivelParaPreparo();
        boolean xburgerDisponivel = cardapio.stream()
                .filter(r -> r.nome().equals("X-Burger FichaChef"))
                .findFirst()
                .orElseThrow()
                .disponivelParaPreparo();

        assertFalse(risotoDisponivel);
        assertTrue(xburgerDisponivel);

        // Segunda execução: idempotência — nada deve ser duplicado
        seeder.run(null);

        assertEquals(15, ingredienteRepository.count());
        assertEquals(5, receitaRepository.count());
        assertEquals(movimentacoesAposPrimeiraCarga, movimentacaoEstoqueRepository.count());
    }
}
