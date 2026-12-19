package br.com.appfitness.aplicacao;

import br.com.appfitness.aplicacao.porta.CatalogoExercicios;
import br.com.appfitness.aplicacao.porta.TreinoRealizadoRepositorio;
import br.com.appfitness.dominio.progresso.RegistroTreino;
import br.com.appfitness.dominio.treino.DiaTreino;
import br.com.appfitness.dominio.treino.GeradorTreino;
import br.com.appfitness.dominio.treino.PlanoTreino;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

public class TreinoServico {

    private final PerfilServico perfis;
    private final CatalogoExercicios exercicios;
    private final TreinoRealizadoRepositorio realizados;
    private final GeradorTreino gerador;
    private final Clock relogio;

    public TreinoServico(PerfilServico perfis, CatalogoExercicios exercicios, TreinoRealizadoRepositorio realizados,
                         GeradorTreino gerador, Clock relogio) {
        this.perfis = perfis;
        this.exercicios = exercicios;
        this.realizados = realizados;
        this.gerador = gerador;
        this.relogio = relogio;
    }

    public PlanoTreino plano() {
        return gerador.gerar(perfis.exigir(), exercicios.todos());
    }

    public void concluir(String nomeTreino) {
        boolean existe = plano().dias().stream().anyMatch(d -> d.nome().equals(nomeTreino));
        if (!existe) {
            throw new IllegalArgumentException("Treino desconhecido: " + nomeTreino);
        }
        realizados.registrar(LocalDate.now(relogio), nomeTreino);
    }

    public List<RegistroTreino> daSemana() {
        LocalDate hoje = LocalDate.now(relogio);
        LocalDate segunda = hoje.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return realizados.listarEntre(segunda, hoje);
    }

    /** Próximo treino da sequência, com base em quantos já foram feitos nesta semana. */
    public DiaTreino proximo(PlanoTreino plano) {
        return plano.dias().get(daSemana().size() % plano.dias().size());
    }
}
