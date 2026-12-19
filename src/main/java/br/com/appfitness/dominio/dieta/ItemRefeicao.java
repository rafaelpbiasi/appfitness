package br.com.appfitness.dominio.dieta;

import br.com.appfitness.dominio.alimento.Alimento;

public record ItemRefeicao(Alimento alimento, int gramas) {

    public double kcal() {
        return alimento.kcal() * gramas / 100.0;
    }

    public double proteina() {
        return alimento.proteina() * gramas / 100.0;
    }

    public double carboidrato() {
        return alimento.carboidrato() * gramas / 100.0;
    }

    public double gordura() {
        return alimento.gordura() * gramas / 100.0;
    }

    /** Ex.: "2 unidades", "1,5 colher de sopa". Vazio quando o alimento não tem medida caseira. */
    public String medidaCaseira() {
        int g = alimento.gramasUnidade();
        if (g <= 0) {
            return "";
        }
        double qtd = Math.max(0.5, Math.round(gramas * 2.0 / g) / 2.0);
        String numero = qtd == Math.rint(qtd)
                ? String.valueOf((long) qtd)
                : String.valueOf(qtd).replace('.', ',');
        return numero + " " + (qtd > 1 ? plural(alimento.unidade()) : alimento.unidade());
    }

    static String plural(String unidade) {
        if (unidade.startsWith("colher")) {
            return unidade.replaceFirst("colher", "colheres");
        }
        int espaco = unidade.indexOf(' ');
        return espaco < 0 ? unidade + "s" : unidade.substring(0, espaco) + "s" + unidade.substring(espaco);
    }
}
