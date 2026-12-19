package br.com.appfitness.dominio.treino;

import java.util.List;

/**
 * @param nome         ex.: "Treino A"
 * @param foco         ex.: "Corpo inteiro"
 * @param diaSemana    dia sugerido, ex.: "Segunda"
 */
public record DiaTreino(String nome, String foco, String diaSemana, List<ExercicioPrescrito> exercicios) {

    public DiaTreino {
        exercicios = List.copyOf(exercicios);
    }
}
