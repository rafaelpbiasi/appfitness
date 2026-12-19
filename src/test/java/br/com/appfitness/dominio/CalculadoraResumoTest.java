package br.com.appfitness.dominio;

import br.com.appfitness.dominio.perfil.Objetivo;
import br.com.appfitness.dominio.perfil.PreferenciaAlimentar;
import br.com.appfitness.dominio.progresso.CalculadoraResumo;
import br.com.appfitness.dominio.progresso.RegistroPeso;
import br.com.appfitness.dominio.progresso.RegistroTreino;
import br.com.appfitness.dominio.progresso.ResumoMensal;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CalculadoraResumoTest {

    private final CalculadoraResumo calc = new CalculadoraResumo();

    @Test
    void resumeMesFechado() {
        YearMonth nov = YearMonth.of(2026, 11);
        List<RegistroPeso> pesos = List.of(
                new RegistroPeso(1L, nov.atDay(2), 80.0),
                new RegistroPeso(2L, nov.atDay(9), 79.4),
                new RegistroPeso(3L, nov.atDay(16), 79.0),
                new RegistroPeso(4L, nov.atDay(30), 78.5));
        List<RegistroTreino> treinos = List.of(
                new RegistroTreino(1L, nov.atDay(3), "Treino A"),
                new RegistroTreino(2L, nov.atDay(5), "Treino B"));

        ResumoMensal r = calc.resumir(nov, Perfis.com(Objetivo.PERDER_GORDURA, PreferenciaAlimentar.ONIVORO, Set.of()),
                pesos, treinos, LocalDate.of(2026, 12, 19));

        assertThat(r.variacaoKg()).isEqualTo(-1.5);
        assertThat(r.mediaKg()).isEqualTo(79.2);
        assertThat(r.treinosPlanejados()).isEqualTo(13); // 3 × 30 / 7
        assertThat(r.destaques().getFirst()).contains("caiu 1,5 kg").contains("na direção");
        assertThat(r.proximoPasso()).contains("regularidade");
    }

    @Test
    void mesAtualContaSoOsDiasQueJaPassaram() {
        YearMonth dez = YearMonth.of(2026, 12);
        ResumoMensal r = calc.resumir(dez, Perfis.padrao(), List.of(), List.of(), LocalDate.of(2026, 12, 7));
        assertThat(r.treinosPlanejados()).isEqualTo(3);
        assertThat(r.temPeso()).isFalse();
    }
}
