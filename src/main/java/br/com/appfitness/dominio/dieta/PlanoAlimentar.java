package br.com.appfitness.dominio.dieta;

import br.com.appfitness.dominio.calculo.MetaNutricional;

import java.util.List;

public record PlanoAlimentar(
        List<RefeicaoSugerida> refeicoes,
        MetaNutricional meta,
        List<String> observacoes,
        List<String> suplementos) {

    public PlanoAlimentar {
        refeicoes = List.copyOf(refeicoes);
        observacoes = List.copyOf(observacoes);
        suplementos = List.copyOf(suplementos);
    }

    public int kcal() {
        return (int) Math.round(somar(ItemRefeicao::kcal));
    }

    public int proteina() {
        return (int) Math.round(somar(ItemRefeicao::proteina));
    }

    public int carboidrato() {
        return (int) Math.round(somar(ItemRefeicao::carboidrato));
    }

    public int gordura() {
        return (int) Math.round(somar(ItemRefeicao::gordura));
    }

    private double somar(java.util.function.ToDoubleFunction<ItemRefeicao> campo) {
        return refeicoes.stream().flatMap(r -> r.itens().stream()).mapToDouble(campo).sum();
    }
}
