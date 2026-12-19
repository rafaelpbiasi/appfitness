package br.com.appfitness.config;

import br.com.appfitness.aplicacao.DietaServico;
import br.com.appfitness.aplicacao.PerfilServico;
import br.com.appfitness.aplicacao.ProgressoServico;
import br.com.appfitness.aplicacao.TreinoServico;
import br.com.appfitness.aplicacao.porta.*;
import br.com.appfitness.dominio.calculo.CalculadoraNutricional;
import br.com.appfitness.dominio.dieta.GeradorDieta;
import br.com.appfitness.dominio.progresso.CalculadoraResumo;
import br.com.appfitness.dominio.treino.GeradorTreino;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/** Domínio e aplicação não conhecem o Spring: a ligação entre as peças fica só aqui. */
@Configuration
class ConfiguracaoAplicacao {

    @Bean
    Clock relogio() {
        return Clock.systemDefaultZone();
    }

    @Bean
    PerfilServico perfilServico(PerfilRepositorio perfis, PesoRepositorio pesos, Clock relogio) {
        return new PerfilServico(perfis, pesos, new CalculadoraNutricional(), relogio);
    }

    @Bean
    DietaServico dietaServico(PerfilServico perfis, CatalogoAlimentos alimentos) {
        return new DietaServico(perfis, alimentos, new GeradorDieta());
    }

    @Bean
    TreinoServico treinoServico(PerfilServico perfis, CatalogoExercicios exercicios,
                                TreinoRealizadoRepositorio realizados, Clock relogio) {
        return new TreinoServico(perfis, exercicios, realizados, new GeradorTreino(), relogio);
    }

    @Bean
    ProgressoServico progressoServico(PesoRepositorio pesos, TreinoRealizadoRepositorio treinos,
                                      PerfilServico perfis, Clock relogio) {
        return new ProgressoServico(pesos, treinos, perfis, new CalculadoraResumo(), relogio);
    }
}
