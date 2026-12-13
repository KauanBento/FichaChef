package br.com.fichachef.api.controller;

import br.com.fichachef.api.dto.movimentacao.MovimentacaoResponseDTO;
import br.com.fichachef.api.exception.GlobalExceptionHandler;
import br.com.fichachef.api.exception.RegraNegocioException;
import br.com.fichachef.api.service.MovimentacaoEstoqueService;
import br.com.fichachef.model.enums.TipoMovimentacao;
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
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MovimentacaoEstoqueController.class)
@Import(GlobalExceptionHandler.class)
class MovimentacaoEstoqueControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MovimentacaoEstoqueService movimentacaoEstoqueService;

    @Test
    void listarHistoricoDeveRetornar200() throws Exception {
        MovimentacaoResponseDTO mov = new MovimentacaoResponseDTO(
                1L, 2L, "Carne Bovina", UnidadeMedida.KG,
                null, null, TipoMovimentacao.ENTRADA,
                new BigDecimal("5.000"), BigDecimal.ZERO, new BigDecimal("5.000"),
                "Compra fornecedor", LocalDateTime.now()
        );
        when(movimentacaoEstoqueService.listarHistorico(null)).thenReturn(List.of(mov));

        mockMvc.perform(get("/api/movimentacoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nomeIngrediente").value("Carne Bovina"))
                .andExpect(jsonPath("$[0].tipo").value("ENTRADA"));
    }

    @Test
    void registrarMovimentacaoValidaDeveRetornar201() throws Exception {
        MovimentacaoResponseDTO criada = new MovimentacaoResponseDTO(
                2L, 2L, "Carne Bovina", UnidadeMedida.KG,
                null, null, TipoMovimentacao.ENTRADA,
                new BigDecimal("3.000"), new BigDecimal("5.000"), new BigDecimal("8.000"),
                "Reposição", LocalDateTime.now()
        );
        when(movimentacaoEstoqueService.registrarMovimentacao(any())).thenReturn(criada);

        mockMvc.perform(post("/api/movimentacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "ingredienteId": 2,
                                  "tipo": "ENTRADA",
                                  "quantidade": 3.000,
                                  "observacao": "Reposição"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.saldoPosterior").value(8.0));
    }

    @Test
    void registrarMovimentacaoPreparoManualDeveRetornar400() throws Exception {
        when(movimentacaoEstoqueService.registrarMovimentacao(any()))
                .thenThrow(new RegraNegocioException(
                        "Movimentações do tipo PREPARO devem ser registradas pelo endpoint de preparo de receitas."
                ));

        mockMvc.perform(post("/api/movimentacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "ingredienteId": 2,
                                  "tipo": "PREPARO",
                                  "quantidade": 1.000
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
