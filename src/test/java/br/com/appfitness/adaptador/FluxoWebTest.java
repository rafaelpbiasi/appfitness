package br.com.appfitness.adaptador;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class FluxoWebTest {

    @Autowired
    WebApplicationContext contexto;
    @Autowired
    JdbcClient jdbc;

    MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).build();
        jdbc.sql("DELETE FROM perfil").update();
        jdbc.sql("DELETE FROM registro_peso").update();
        jdbc.sql("DELETE FROM registro_treino").update();
    }

    private void cadastrar() throws Exception {
        mvc.perform(post("/perfil")
                        .param("nome", "Rafa").param("idade", "30").param("sexo", "MASCULINO")
                        .param("alturaCm", "178").param("pesoKg", "82.5").param("nivelAtividade", "MODERADO")
                        .param("objetivo", "PERDER_GORDURA").param("preferencia", "ONIVORO")
                        .param("alergias", "LACTOSE").param("alimentosEvitar", "beterraba")
                        .param("diasTreino", "4").param("localTreino", "ACADEMIA").param("experiencia", "INTERMEDIARIO"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void semPerfilVaiParaCadastro() throws Exception {
        mvc.perform(get("/")).andExpect(redirectedUrl("/perfil"));
        mvc.perform(get("/dieta")).andExpect(redirectedUrl("/perfil"));
        mvc.perform(get("/perfil")).andExpect(status().isOk()).andExpect(content().string(containsString("Vamos começar")));
    }

    @Test
    void cadastroInvalidoMostraErros() throws Exception {
        mvc.perform(post("/perfil").param("idade", "15").param("pesoKg", "82"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("maiores de 18")));
    }

    @Test
    void fluxoCompleto() throws Exception {
        cadastrar();

        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Olá, Rafa!")))
                .andExpect(content().string(containsString("82,5")));

        mvc.perform(get("/dieta")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Sugestão de dieta")))
                .andExpect(content().string(containsString("nutricionista")))
                .andExpect(content().string(not(containsString("Iogurte"))))
                .andExpect(content().string(not(containsString("Beterraba"))));

        mvc.perform(get("/treino")).andExpect(status().isOk())
                .andExpect(content().string(containsString("educador físico")))
                .andExpect(content().string(containsString("Treino D")));

        mvc.perform(post("/treino/concluir").param("nome", "Treino A")).andExpect(redirectedUrl("/treino"));

        String ontem = LocalDate.now().minusDays(7).toString();
        mvc.perform(post("/peso").param("data", ontem).param("peso", "83,4")).andExpect(redirectedUrl("/peso"));
        mvc.perform(get("/peso")).andExpect(status().isOk())
                .andExpect(content().string(containsString("<svg")))
                .andExpect(content().string(containsString("83,4 kg")));

        mvc.perform(get("/resumo")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Resumo mensal")));
    }
}
