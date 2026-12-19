package br.com.appfitness.dominio;

import br.com.appfitness.dominio.calculo.CalculadoraNutricional;
import br.com.appfitness.dominio.calculo.MetaNutricional;
import br.com.appfitness.dominio.perfil.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CalculadoraNutricionalTest {

    private final CalculadoraNutricional calc = new CalculadoraNutricional();

    @Test
    void calculaTmbEGastoPorMifflinStJeor() {
        // 10*70 + 6.25*175 - 5*30 + 5 = 1648.75 ; × 1.55 = 2555.6
        MetaNutricional m = calc.calcular(Perfis.padrao(), 70);
        assertThat(m.taxaMetabolicaBasal()).isEqualTo(1649);
        assertThat(m.gastoDiario()).isEqualTo(2556);
        assertThat(m.calorias()).isEqualTo(2560);
        assertThat(m.proteinaG()).isEqualTo(112); // 1.6 g/kg
        assertThat(m.imc()).isEqualTo(22.9);
        assertThat(m.classificacaoImc()).isEqualTo("Peso adequado");
        assertThat(m.aguaMl()).isEqualTo(2450);
    }

    @Test
    void macrosFechamAsCalorias() {
        MetaNutricional m = calc.calcular(Perfis.com(Objetivo.GANHAR_MASSA, PreferenciaAlimentar.ONIVORO, Set.of()), 70);
        int kcalMacros = m.proteinaG() * 4 + m.carboidratoG() * 4 + m.gorduraG() * 9;
        assertThat(kcalMacros).isBetween(m.calorias() - 15, m.calorias() + 15);
    }

    @Test
    void perderGorduraNaoFicaAbaixoDoPiso() {
        Perfil p = new Perfil("", 70, Sexo.FEMININO, 150, 45, NivelAtividade.SEDENTARIO, Objetivo.PERDER_GORDURA,
                PreferenciaAlimentar.ONIVORO, Set.of(), List.of(), 2, LocalTreino.CASA, Experiencia.INICIANTE);
        MetaNutricional m = calc.calcular(p, 45);
        assertThat(m.calorias()).isEqualTo(1200);
        assertThat(m.caloriasNoPisoMinimo()).isTrue();
    }

    @Test
    void obesidadeUsaPesoDeReferenciaParaProteina() {
        Perfil p = Perfis.com(Objetivo.PERDER_GORDURA, PreferenciaAlimentar.ONIVORO, Set.of());
        MetaNutricional m = calc.calcular(p, 120); // IMC 39,2
        // peso de referência = 25 × 1,75² = 76,6 kg ; × 2,0 = 153 g
        assertThat(m.proteinaG()).isEqualTo(153);
        assertThat(m.classificacaoImc()).isEqualTo("Obesidade");
    }

    @Test
    void recusaMenorDeIdade() {
        assertThatThrownBy(() -> new Perfil("", 16, Sexo.MASCULINO, 170, 60, NivelAtividade.LEVE, Objetivo.MANTER,
                PreferenciaAlimentar.ONIVORO, Set.of(), List.of(), 3, LocalTreino.CASA, Experiencia.INICIANTE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("idade");
    }
}
