package br.com.appfitness.dominio;

import br.com.appfitness.dominio.alimento.Alimento;
import br.com.appfitness.dominio.alimento.OrigemAlimento;
import br.com.appfitness.dominio.calculo.CalculadoraNutricional;
import br.com.appfitness.dominio.dieta.GeradorDieta;
import br.com.appfitness.dominio.dieta.ItemRefeicao;
import br.com.appfitness.dominio.dieta.PlanoAlimentar;
import br.com.appfitness.dominio.perfil.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class GeradorDietaTest {

    private final List<Alimento> catalogo = Catalogos.alimentos();
    private final GeradorDieta gerador = new GeradorDieta();
    private final CalculadoraNutricional calc = new CalculadoraNutricional();

    private PlanoAlimentar gerar(Perfil p, int variacao) {
        return gerador.gerar(p, calc.calcular(p, p.pesoKg()), catalogo, variacao);
    }

    private static List<Alimento> alimentos(PlanoAlimentar plano) {
        return plano.refeicoes().stream().flatMap(r -> r.itens().stream()).map(ItemRefeicao::alimento).toList();
    }

    @ParameterizedTest
    @EnumSource(Objetivo.class)
    void caloriasFicamPertoDaMeta(Objetivo objetivo) {
        for (int v = 0; v < 10; v++) {
            PlanoAlimentar plano = gerar(Perfis.com(objetivo, PreferenciaAlimentar.ONIVORO, Set.of()), v);
            assertThat(plano.kcal()).as("variação %d", v)
                    .isBetween((int) (plano.meta().calorias() * 0.85), (int) (plano.meta().calorias() * 1.15));
            assertThat(plano.refeicoes()).hasSize(4).allSatisfy(r -> assertThat(r.itens()).isNotEmpty());
        }
    }

    @Test
    void respeitaAlergiasEmTodasAsVariacoes() {
        Set<Alergeno> alergias = EnumSet.of(Alergeno.LACTOSE, Alergeno.GLUTEN, Alergeno.OVO, Alergeno.PEIXE);
        for (int v = 0; v < 20; v++) {
            PlanoAlimentar plano = gerar(Perfis.com(Objetivo.MANTER, PreferenciaAlimentar.ONIVORO, alergias), v);
            assertThat(alimentos(plano)).allSatisfy(a -> assertThat(a.alergenos()).doesNotContainAnyElementsOf(alergias));
        }
    }

    @Test
    void veganoNaoRecebeNadaDeOrigemAnimal() {
        for (int v = 0; v < 20; v++) {
            PlanoAlimentar plano = gerar(Perfis.com(Objetivo.GANHAR_MASSA, PreferenciaAlimentar.VEGANO, Set.of()), v);
            assertThat(alimentos(plano)).allSatisfy(a -> assertThat(a.origem()).isEqualTo(OrigemAlimento.VEGETAL));
            assertThat(plano.suplementos()).anyMatch(s -> s.contains("B12"));
        }
    }

    @Test
    void vegetarianoNaoRecebeCarne() {
        for (int v = 0; v < 20; v++) {
            PlanoAlimentar plano = gerar(Perfis.com(Objetivo.MANTER, PreferenciaAlimentar.VEGETARIANO, Set.of()), v);
            assertThat(alimentos(plano)).noneMatch(a -> a.origem() == OrigemAlimento.CARNE);
        }
    }

    @Test
    void alimentosEvitadosSaemPeloNome() {
        Perfil base = Perfis.padrao();
        Perfil p = new Perfil(base.nome(), base.idade(), base.sexo(), base.alturaCm(), base.pesoKg(),
                base.nivelAtividade(), base.objetivo(), base.preferencia(), base.alergias(),
                List.of("Beterraba", " frango "), base.diasTreino(), base.localTreino(), base.experiencia());
        for (int v = 0; v < 20; v++) {
            assertThat(alimentos(gerar(p, v)))
                    .noneMatch(a -> a.nome().toLowerCase().contains("beterraba") || a.nome().toLowerCase().contains("frango"));
        }
    }

    @Test
    void variacoesDiferentesTrocamAlimentos() {
        Perfil p = Perfis.padrao();
        assertThat(alimentos(gerar(p, 0))).isNotEqualTo(alimentos(gerar(p, 1)));
    }

    @Test
    void contaveisVemEmUnidadesInteiras() {
        for (int v = 0; v < 20; v++) {
            gerar(Perfis.padrao(), v).refeicoes().stream().flatMap(r -> r.itens().stream())
                    .filter(i -> i.alimento().contavel())
                    .forEach(i -> assertThat(i.gramas() % i.alimento().gramasUnidade()).isZero());
        }
    }
}
