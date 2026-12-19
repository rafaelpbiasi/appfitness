package br.com.appfitness.dominio.treino;

import java.util.List;

public record PlanoTreino(String divisao, List<DiaTreino> dias, String cardio, List<String> orientacoes) {

    public PlanoTreino {
        dias = List.copyOf(dias);
        orientacoes = List.copyOf(orientacoes);
    }
}
