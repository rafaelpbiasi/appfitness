package br.com.appfitness.dominio;

import br.com.appfitness.dominio.perfil.*;

import java.util.List;
import java.util.Set;

public final class Perfis {
    private Perfis() {
    }

    public static Perfil padrao() {
        return com(Objetivo.MANTER, PreferenciaAlimentar.ONIVORO, Set.of());
    }

    public static Perfil com(Objetivo objetivo, PreferenciaAlimentar preferencia, Set<Alergeno> alergias) {
        return new Perfil("Ana", 30, Sexo.MASCULINO, 175, 70, NivelAtividade.MODERADO, objetivo, preferencia,
                alergias, List.of(), 3, LocalTreino.ACADEMIA, Experiencia.INICIANTE);
    }
}
