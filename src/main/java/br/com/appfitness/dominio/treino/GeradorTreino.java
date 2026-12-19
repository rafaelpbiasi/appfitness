package br.com.appfitness.dominio.treino;

import br.com.appfitness.dominio.exercicio.Exercicio;
import br.com.appfitness.dominio.exercicio.GrupoMuscular;
import br.com.appfitness.dominio.perfil.Experiencia;
import br.com.appfitness.dominio.perfil.Objetivo;
import br.com.appfitness.dominio.perfil.Perfil;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static br.com.appfitness.dominio.exercicio.GrupoMuscular.*;

/** Escolhe a divisão pelo número de dias e monta cada dia com exercícios do local escolhido. */
public class GeradorTreino {

    record Modelo(String foco, List<GrupoMuscular> grupos) {}

    private static final Modelo CORPO_INTEIRO_A = new Modelo("Corpo inteiro",
            List.of(QUADRICEPS, PEITO, COSTAS, OMBRO, POSTERIOR, ABDOMEN, BICEPS));
    private static final Modelo CORPO_INTEIRO_B = new Modelo("Corpo inteiro",
            List.of(POSTERIOR, COSTAS, PEITO, QUADRICEPS, GLUTEO, TRICEPS, ABDOMEN));
    private static final Modelo SUPERIOR = new Modelo("Parte de cima",
            List.of(PEITO, COSTAS, OMBRO, COSTAS, PEITO, BICEPS, TRICEPS));
    private static final Modelo INFERIOR = new Modelo("Pernas e abdômen",
            List.of(QUADRICEPS, POSTERIOR, GLUTEO, QUADRICEPS, PANTURRILHA, ABDOMEN, POSTERIOR));
    private static final Modelo EMPURRAR = new Modelo("Peito, ombros e tríceps",
            List.of(PEITO, OMBRO, PEITO, TRICEPS, OMBRO, TRICEPS, ABDOMEN));
    private static final Modelo PUXAR = new Modelo("Costas e bíceps",
            List.of(COSTAS, COSTAS, BICEPS, COSTAS, BICEPS, OMBRO, ABDOMEN));
    private static final Modelo PERNAS = new Modelo("Pernas",
            List.of(QUADRICEPS, POSTERIOR, GLUTEO, QUADRICEPS, PANTURRILHA, POSTERIOR, ABDOMEN));

    private static final List<List<String>> DIAS_SEMANA = List.of(
            List.of(),
            List.of(),
            List.of("Segunda", "Quinta"),
            List.of("Segunda", "Quarta", "Sexta"),
            List.of("Segunda", "Terça", "Quinta", "Sexta"),
            List.of("Segunda", "Terça", "Quarta", "Quinta", "Sexta"),
            List.of("Segunda", "Terça", "Quarta", "Quinta", "Sexta", "Sábado"));

    public PlanoTreino gerar(Perfil perfil, List<Exercicio> catalogo) {
        List<Exercicio> disponiveis = catalogo.stream()
                .filter(e -> e.locais().contains(perfil.localTreino()))
                .sorted(Comparator.comparing(Exercicio::id))
                .toList();

        int dias = perfil.diasTreino();
        String divisao;
        List<Modelo> modelos;
        if (dias <= 3 || perfil.experiencia() == Experiencia.INICIANTE && dias <= 4) {
            divisao = "Corpo inteiro (A/B alternados)";
            modelos = alternar(List.of(CORPO_INTEIRO_A, CORPO_INTEIRO_B), dias);
        } else if (dias == 4 || perfil.experiencia() == Experiencia.INICIANTE) {
            divisao = "Parte de cima / Pernas";
            modelos = alternar(List.of(SUPERIOR, INFERIOR), dias);
        } else if (dias == 5) {
            divisao = "Empurrar / Puxar / Pernas + Cima / Pernas";
            modelos = List.of(EMPURRAR, PUXAR, PERNAS, SUPERIOR, INFERIOR);
        } else {
            divisao = "Empurrar / Puxar / Pernas (2 vezes na semana)";
            modelos = alternar(List.of(EMPURRAR, PUXAR, PERNAS), dias);
        }

        List<DiaTreino> diasTreino = new ArrayList<>();
        for (int i = 0; i < modelos.size(); i++) {
            Modelo modelo = modelos.get(i);
            int repeticaoDoModelo = (int) modelos.subList(0, i).stream().filter(m -> m == modelo).count();
            diasTreino.add(new DiaTreino(
                    "Treino " + (char) ('A' + i),
                    modelo.foco(),
                    DIAS_SEMANA.get(dias).get(i),
                    montarDia(modelo, disponiveis, perfil, repeticaoDoModelo)));
        }

        return new PlanoTreino(divisao, diasTreino, cardio(perfil.objetivo()), orientacoes(perfil));
    }

    private static List<Modelo> alternar(List<Modelo> base, int dias) {
        List<Modelo> lista = new ArrayList<>();
        for (int i = 0; i < dias; i++) {
            lista.add(base.get(i % base.size()));
        }
        return lista;
    }

    private List<ExercicioPrescrito> montarDia(Modelo modelo, List<Exercicio> disponiveis, Perfil perfil,
                                               int variacao) {
        int limite = perfil.experiencia().maxExerciciosPorDia();
        Set<String> usados = new HashSet<>();
        List<ExercicioPrescrito> lista = new ArrayList<>();
        int[] vezesPorGrupo = new int[GrupoMuscular.values().length];

        for (GrupoMuscular grupo : modelo.grupos()) {
            if (lista.size() >= limite) {
                break;
            }
            List<Exercicio> candidatos = disponiveis.stream()
                    .filter(e -> e.grupo() == grupo && !usados.contains(e.id()))
                    .toList();
            if (candidatos.isEmpty()) {
                continue;
            }
            int vez = vezesPorGrupo[grupo.ordinal()]++;
            Exercicio escolhido = candidatos.get(Math.floorMod(variacao * 2 + vez, candidatos.size()));
            usados.add(escolhido.id());
            lista.add(prescrever(escolhido, lista.size(), perfil));
        }
        return lista;
    }

    private static ExercicioPrescrito prescrever(Exercicio exercicio, int posicao, Perfil perfil) {
        boolean principal = posicao < 2 && exercicio.grupo() != ABDOMEN;
        int series = perfil.experiencia() == Experiencia.INICIANTE ? 3 : (principal ? 4 : 3);

        String repeticoes;
        if (exercicio.isometrico()) {
            repeticoes = perfil.experiencia() == Experiencia.INICIANTE ? "20–30 s" : "30–45 s";
        } else if (exercicio.grupo() == ABDOMEN || exercicio.grupo() == PANTURRILHA) {
            repeticoes = "15–20";
        } else {
            repeticoes = switch (perfil.objetivo()) {
                case PERDER_GORDURA -> "12–15";
                case MANTER -> "10–12";
                case GANHAR_MASSA -> "8–12";
            };
        }
        int descanso = switch (perfil.objetivo()) {
            case PERDER_GORDURA -> 60;
            case MANTER -> 75;
            case GANHAR_MASSA -> principal ? 120 : 90;
        };
        return new ExercicioPrescrito(exercicio, series, repeticoes, descanso);
    }

    private static String cardio(Objetivo objetivo) {
        return switch (objetivo) {
            case PERDER_GORDURA -> "20 a 30 minutos de cardio moderado (caminhada rápida, bicicleta ou elíptico) "
                    + "depois do treino ou nos dias livres.";
            case MANTER -> "15 a 20 minutos de cardio leve a moderado, 2 a 3 vezes por semana.";
            case GANHAR_MASSA -> "5 a 10 minutos de aquecimento leve antes do treino. "
                    + "Cardio longo pode ficar para 1 ou 2 dias da semana.";
        };
    }

    private static List<String> orientacoes(Perfil perfil) {
        List<String> lista = new ArrayList<>();
        lista.add("Aqueça 5 a 10 minutos antes de começar e faça 1 série leve do primeiro exercício.");
        lista.add("Escolha uma carga em que as últimas repetições fiquem difíceis, mas sem perder a postura.");
        lista.add("Quando completar todas as séries no topo da faixa de repetições, aumente um pouco a carga.");
        if (perfil.experiencia() == Experiencia.INICIANTE) {
            lista.add("Nas primeiras semanas, priorize aprender o movimento. Peça ajuda ao educador físico da academia.");
        }
        lista.add("Pare se sentir dor articular, tontura ou falta de ar fora do normal.");
        return lista;
    }
}
