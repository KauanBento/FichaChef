package br.com.fichachef.api.controller;

import br.com.fichachef.api.dto.ingrediente.IngredienteDetalheResponseDTO;
import br.com.fichachef.api.dto.ingrediente.IngredienteResponseDTO;
import br.com.fichachef.api.exception.ConflitoDadosException;
import br.com.fichachef.api.exception.GlobalExceptionHandler;
import br.com.fichachef.api.exception.RecursoNaoEncontradoException;
import br.com.fichachef.api.service.IngredienteService;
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
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(IngredienteController.class)
@Import(GlobalExceptionHandler.class)
class IngredienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IngredienteService ingredienteService;

    @Test
    void listarDeveRetornar200ComIngredientes() throws Exception {
        IngredienteResponseDTO dto = new IngredienteResponseDTO(
                1L, "Pão de Brioche", UnidadeMedida.UN,
                new BigDecimal("20.000"), new BigDecimal("5.000"),
                false, LocalDateTime.now(), LocalDateTime.now()
        );
        when(ingredienteService.listarTodos(null)).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/ingredientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nome").value("Pão de Brioche"))
                .andExpect(jsonPath("$[0].estoqueBaixo").value(false));
    }

    @Test
    void buscarPorIdInexistenteDeveRetornar404Padronizado() throws Exception {
        when(ingredienteService.buscarPorId(99L))
                .thenThrow(new RecursoNaoEncontradoException("Ingrediente não encontrado com o ID 99."));

        mockMvc.perform(get("/api/ingredientes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem").value("Ingrediente não encontrado com o ID 99."));
    }

    @Test
    void buscarPorIdComParametroInvalidoDeveRetornar400() throws Exception {
        mockMvc.perform(get("/api/ingredientes/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Parâmetro inválido"));
    }

    @Test
    void cadastrarValidoDeveRetornar201() throws Exception {
        IngredienteResponseDTO criado = new IngredienteResponseDTO(
                2L, "Carne Bovina", UnidadeMedida.KG,
                new BigDecimal("5.000"), new BigDecimal("1.000"),
                false, LocalDateTime.now(), LocalDateTime.now()
        );
        when(ingredienteService.cadastrar(any())).thenReturn(criado);

        mockMvc.perform(post("/api/ingredientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Carne Bovina",
                                  "unidadeMedida": "KG",
                                  "saldoInicial": 5.000,
                                  "estoqueMinimo": 1.000
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.nome").value("Carne Bovina"));
    }

    @Test
    void cadastrarComMaisDeTresCasasDecimaisDeveRetornar400PorDigits() throws Exception {
        mockMvc.perform(post("/api/ingredientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Tempero",
                                  "unidadeMedida": "KG",
                                  "saldoInicial": 1.1234,
                                  "estoqueMinimo": 0.500
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.saldoInicial").exists());
    }

    @Test
    void atualizarDeveRetornar200() throws Exception {
        IngredienteResponseDTO atualizado = new IngredienteResponseDTO(
                1L, "Pão Brioche Artesanal", UnidadeMedida.UN,
                new BigDecimal("20.000"), new BigDecimal("8.000"),
                false, LocalDateTime.now(), LocalDateTime.now()
        );
        when(ingredienteService.atualizar(eq(1L), any())).thenReturn(atualizado);

        mockMvc.perform(put("/api/ingredientes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Pão Brioche Artesanal",
                                  "unidadeMedida": "UN",
                                  "saldoInicial": null,
                                  "estoqueMinimo": 8
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Pão Brioche Artesanal"));
    }

    @Test
    void excluirComConflitoDeveRetornar409() throws Exception {
        doThrow(new ConflitoDadosException("Não é possível excluir: ingrediente utilizado na(s) receita(s): X-Burger."))
                .when(ingredienteService).excluir(2L);

        mockMvc.perform(delete("/api/ingredientes/2"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.mensagem").value("Não é possível excluir: ingrediente utilizado na(s) receita(s): X-Burger."));
    }

    @Test
    void excluirLivreDeveRetornar204() throws Exception {
        doNothing().when(ingredienteService).excluir(3L);

        mockMvc.perform(delete("/api/ingredientes/3"))
                .andExpect(status().isNoContent());
    }

    @Test
    void buscarPorIdExistenteDeveRetornarDetalhesEReceitas() throws Exception {
        IngredienteDetalheResponseDTO detalhe = new IngredienteDetalheResponseDTO(
                1L, "Pão de Brioche", UnidadeMedida.UN,
                new BigDecimal("20"), new BigDecimal("5"), false,
                LocalDateTime.now(), LocalDateTime.now(),
                List.of(new IngredienteDetalheResponseDTO.ReceitaVinculadaDTO(10L, "X-Burger", BigDecimal.ONE))
        );
        when(ingredienteService.buscarPorId(1L)).thenReturn(detalhe);

        mockMvc.perform(get("/api/ingredientes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.receitasQueUtilizam[0].nomeReceita").value("X-Burger"));
    }
}
