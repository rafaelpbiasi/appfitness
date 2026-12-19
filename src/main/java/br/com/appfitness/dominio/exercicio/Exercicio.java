package br.com.appfitness.dominio.exercicio;

import br.com.appfitness.dominio.perfil.LocalTreino;

import java.util.Set;

/**
 * @param imagemId pasta do exercício no free-exercise-db (domínio público, Unlicense); vazio se não houver
 * @param isometrico exercício medido em segundos (ex.: prancha) em vez de repetições
 */
public record Exercicio(
        String id,
        String nome,
        GrupoMuscular grupo,
        Set<LocalTreino> locais,
        String imagemId,
        boolean isometrico,
        String dica) {

    public Exercicio {
        locais = Set.copyOf(locais);
        imagemId = imagemId == null ? "" : imagemId;
        dica = dica == null ? "" : dica;
    }
}
