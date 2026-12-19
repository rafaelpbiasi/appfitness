package br.com.appfitness.dominio.alimento;

import br.com.appfitness.dominio.perfil.Alergeno;
import br.com.appfitness.dominio.perfil.Perfil;
import br.com.appfitness.dominio.perfil.PreferenciaAlimentar;

import java.util.Collections;
import java.util.Locale;
import java.util.Set;

/**
 * Alimento com composição por 100 g (base: Tabela TACO, NEPA/UNICAMP).
 *
 * @param unidade        nome da medida caseira (ex.: "unidade", "colher de sopa"); vazio se não houver
 * @param gramasUnidade  gramas de uma medida caseira; 0 se não houver
 */
public record Alimento(
        String id,
        String nome,
        CategoriaAlimento categoria,
        double kcal,
        double proteina,
        double carboidrato,
        double gordura,
        Set<Alergeno> alergenos,
        OrigemAlimento origem,
        Set<TipoRefeicao> refeicoes,
        int porcaoMinG,
        int porcaoPadraoG,
        int porcaoMaxG,
        String unidade,
        int gramasUnidade) {

    public Alimento {
        alergenos = alergenos == null ? Set.of() : Set.copyOf(alergenos);
        refeicoes = refeicoes == null ? Set.of() : Set.copyOf(refeicoes);
        unidade = unidade == null ? "" : unidade;
        if (porcaoMinG <= 0 || porcaoMinG > porcaoPadraoG || porcaoPadraoG > porcaoMaxG) {
            throw new IllegalArgumentException("Porções inválidas para " + id);
        }
    }

    /** Alimentos contados em unidades inteiras (ovo, fatia de pão, fruta). */
    public boolean contavel() {
        return gramasUnidade > 0 && (unidade.equals("unidade") || unidade.equals("fatia"));
    }

    public boolean compativelCom(Perfil perfil) {
        if (!Collections.disjoint(alergenos, perfil.alergias())) {
            return false;
        }
        PreferenciaAlimentar pref = perfil.preferencia();
        if (pref == PreferenciaAlimentar.VEGETARIANO && origem == OrigemAlimento.CARNE) {
            return false;
        }
        if (pref == PreferenciaAlimentar.VEGANO && origem != OrigemAlimento.VEGETAL) {
            return false;
        }
        String nomeMinusculo = nome.toLowerCase(Locale.ROOT);
        return perfil.alimentosEvitar().stream().noneMatch(nomeMinusculo::contains);
    }
}
