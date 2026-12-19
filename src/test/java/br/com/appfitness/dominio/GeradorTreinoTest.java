package br.com.appfitness.dominio;

import br.com.appfitness.dominio.exercicio.Exercicio;
import br.com.appfitness.dominio.perfil.*;
import br.com.appfitness.dominio.treino.DiaTreino;
import br.com.appfitness.dominio.treino.GeradorTreino;
import br.com.appfitness.dominio.treino.PlanoTreino;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class GeradorTreinoTest {

    private final List<Exercicio> catalogo = Catalogos.exercicios();
    private final GeradorTreino gerador = new GeradorTreino();

    static Stream<Arguments> combinacoes() {
        return Stream.of(2, 3, 4, 5, 6).flatMap(d -> Stream.of(LocalTreino.values()).flatMap(l ->
                Stream.of(Experiencia.values()).map(e -> Arguments.of(d, l, e))));
    }

    @ParameterizedTest
    @MethodSource("combinacoes")
    void montaUmDiaPorTreinoSemRepetirExercicioNoDia(int dias, LocalTreino local, Experiencia exp) {
        Perfil p = new Perfil("", 30, Sexo.FEMININO, 165, 60, NivelAtividade.LEVE, Objetivo.GANHAR_MASSA,
                PreferenciaAlimentar.ONIVORO, Set.of(), List.of(), dias, local, exp);
        PlanoTreino plano = gerador.gerar(p, catalogo);

        assertThat(plano.dias()).hasSize(dias);
        for (DiaTreino dia : plano.dias()) {
            assertThat(dia.exercicios()).hasSizeBetween(4, exp.maxExerciciosPorDia());
            Set<String> ids = new HashSet<>();
            dia.exercicios().forEach(e -> {
                assertThat(ids.add(e.exercicio().id())).as("repetido: " + e.exercicio().id()).isTrue();
                assertThat(e.exercicio().locais()).contains(local);
            });
        }
    }
}
