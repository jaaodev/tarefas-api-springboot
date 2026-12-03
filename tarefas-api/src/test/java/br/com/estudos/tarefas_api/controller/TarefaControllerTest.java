package br.com.estudos.tarefas_api.controller;

import br.com.estudos.tarefas_api.dto.CadastroTarefaDTO;
import br.com.estudos.tarefas_api.entity.Tarefa;
import br.com.estudos.tarefas_api.service.TarefaService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TarefaController.class)
public class TarefaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TarefaService tarefaService;

    @Test
    void deveRetornarSaudacao() throws Exception {
        mockMvc.perform(get("/tarefas"))
                .andExpect(status().isOk())
                .andExpect(content().string("Bem-vindo à API de tarefas!"));
    }

    @Test
    void deveBuscarTarefaPorId() throws Exception {
        Tarefa tarefa = new Tarefa(
                1,
                "Estudar MockMvc",
                false
        );

        when(tarefaService.buscarPorId(1))
                .thenReturn(tarefa);

        mockMvc.perform(get("/tarefas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.descricao").value("Estudar MockMvc"))
                .andExpect(jsonPath("$.concluida").value(false));

        verify(tarefaService).buscarPorId(1);
    }

    @Test
    void deveRetornar404QuandoTarefaNaoExiste() throws Exception {
        when(tarefaService.buscarPorId(999))
                .thenThrow(new NoSuchElementException("Tarefa não encontrada."));

        mockMvc.perform(get("/tarefas/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Tarefa não encontrada."));

        verify(tarefaService).buscarPorId(999);
    }

    @Test
    void deveCadastrarTarefaComSucesso() throws Exception {
        String json = """
                {
                    "descricao": "Estudar MockMvc",
                    "concluida": false,
                    "usuarioId": 1
                }
                """;

        mockMvc.perform(post("/tarefas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(content().string("Tarefa cadastrada com sucesso!"));

        ArgumentCaptor<CadastroTarefaDTO> captor = ArgumentCaptor.forClass(CadastroTarefaDTO.class);

        verify(tarefaService).cadastrarTarefa(captor.capture());

        CadastroTarefaDTO dtoCapturado = captor.getValue();

        assertEquals(
                "Estudar MockMvc",
                dtoCapturado.getDescricao()
                );
        assertFalse(
                dtoCapturado.isConcluida()
        );
        assertEquals(
                1,
                dtoCapturado.getUsuarioId()
        );
    }

    @Test
    void deveRetornar400QuandoDescricaoVazia() throws Exception {
        String json = """
                {
                  "descricao": "",
                  "concluida": false,
                  "usuarioId": 1
                }
                """;

        mockMvc.perform(post("/tarefas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());

        verify(tarefaService, never()).cadastrarTarefa(any());
    }

    @Test
    void deveRetornar400QuandoUsuarioIdInvalido() throws Exception {
        String json = """
                {
                  "descricao": "Estudar MockMvc",
                  "concluida": false,
                  "usuarioId": 0
                }
                """;

        mockMvc.perform(post("/tarefas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("O id deve ser maior que zero."));

        verify(tarefaService, never()).cadastrarTarefa(any());
    }

    @Test
    void deveRetornar400QuandoUsuarioIdAusente() throws Exception {
        String json = """
                {
                  "descricao": "Estudar MockMvc",
                  "concluida": false
                }
                """;

        mockMvc.perform(post("/tarefas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("O usuário é obrigatório!"));

        verify(tarefaService, never()).cadastrarTarefa(any());
    }

    @Test
    void deveConcluirTarefaComSucesso() throws Exception {
        mockMvc.perform(patch("/tarefas/1/concluir"))
                .andExpect(status().isOk())
                .andExpect(content().string("Tarefa concluida com sucesso."));

        verify(tarefaService).concluirTarefa(1);
    }

    @Test
    void deveRetornar404AoConcluirTarefaInexistente() throws Exception {
        doThrow(new NoSuchElementException("Tarefa não encontrada."))
                .when(tarefaService)
                .concluirTarefa(999);

        mockMvc.perform(patch("/tarefas/999/concluir"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Tarefa não encontrada."));

        verify(tarefaService).concluirTarefa(999);
    }

    @Test
    void deveDeletarTarefaComSucesso() throws Exception {
        mockMvc.perform(delete("/tarefas/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Tarefa deletada com sucesso."));

        verify(tarefaService).deletarTarefa(1);
    }

    @Test
    void deveRetornar404AoDeletarTarefaInexistente() throws Exception {
        doThrow(new NoSuchElementException("Tarefa não encontrada."))
                .when(tarefaService)
                .deletarTarefa(999);

        mockMvc.perform(delete("/tarefas/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Tarefa não encontrada."));

        verify(tarefaService).deletarTarefa(999);
    }
}
