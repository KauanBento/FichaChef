package br.com.fichachef.api.controller;

import br.com.fichachef.api.dto.receita.ItemReceitaDetalheResponseDTO;
import br.com.fichachef.api.dto.receita.ReceitaDetalheResponseDTO;
import br.com.fichachef.api.dto.receita.ReceitaResumoResponseDTO;
import br.com.fichachef.api.exception.GlobalExceptionHandler;
import br.com.fichachef.api.exception.RegraNegocioException;
import br.com.fichachef.api.service.ReceitaService;
import br.com.fichachef.model.enums.UnidadeMedida;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReceitaController.class)
@Import(GlobalExceptionHandler.class)
class ReceitaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReceitaService receitaService;

    @Test
    void listarTodasDeveRetornar200() throws Exception {
        ReceitaResumoResponseDTO resumo = new ReceitaResumoResponseDTO(
                10L, "X-Burger FichaChef", new BigDecimal("28.00"), 3, true
        );
        when(receitaService.listarTodas(null)).thenReturn(List.of(resumo));

        mockMvc.perform(get("/api/receitas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("X-Burger FichaChef"))
                .andExpect(jsonPath("$[0].disponivelParaPreparo").value(true));
    }

    @Test
    void cadastrarSemItensDeveRetornar400() throws Exception {
        mockMvc.perform(post("/api/receitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Prato Vazio",
                                  "modoPreparo": "Sem itens",
                                  "precoVenda": 25.00,
                                  "itens": []
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.itens").exists());
    }

    @Test
    void cadastrarValidoDeveRetornar201() throws Exception {
        ReceitaDetalheResponseDTO detalhe = new ReceitaDetalheResponseDTO(
                10L, "X-Burger FichaChef", "Grelhar e montar.", new BigDecimal("28.00"),
                true, LocalDateTime.now(), LocalDateTime.now(),
                List.of(new ItemReceitaDetalheResponseDTO(
                        1L, 2L, "Carne Bovina", UnidadeMedida.KG,
                        new BigDecimal("0.150"), new BigDecimal("5.000"), true
                ))
        );
        when(receitaService.cadastrar(any())).thenReturn(detalhe);

        mockMvc.perform(post("/api/receitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "X-Burger FichaChef",
                                  "modoPreparo": "Grelhar e montar.",
                                  "precoVenda": 28.00,
                                  "itens": [
                                    { "ingredienteId": 2, "quantidade": 0.150 }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.itens[0].nomeIngrediente").value("Carne Bovina"));
    }

    @Test
    void prepararPratoSemEstoqueDeveRetornar400ComMensagemDetalhada() throws Exception {
        when(receitaService.prepararPrato(eq(10L), any()))
                .thenThrow(new RegraNegocioException("Estoque insuficiente para preparar 2x X-Burger."));

        mockMvc.perform(post("/api/receitas/10/preparar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "quantidadePorcoes": 2 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Estoque insuficiente para preparar 2x X-Burger."));
    }

    @Test
    void prepararPratoComPorcoesZeroDeveFalharNaValidacao() throws Exception {
        mockMvc.perform(post("/api/receitas/10/preparar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "quantidadePorcoes": 0 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.quantidadePorcoes").exists());
    }

    @Test
    void excluirReceitaDeveRetornar204() throws Exception {
        doNothing().when(receitaService).excluir(10L);

        mockMvc.perform(delete("/api/receitas/10"))
                .andExpect(status().isNoContent());
    }
}
