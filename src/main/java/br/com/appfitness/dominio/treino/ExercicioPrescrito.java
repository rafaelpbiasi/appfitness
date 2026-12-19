package br.com.appfitness.dominio.treino;

import br.com.appfitness.dominio.exercicio.Exercicio;

public record ExercicioPrescrito(Exercicio exercicio, int series, String repeticoes, int descansoSegundos) {
}
