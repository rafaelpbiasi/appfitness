package br.com.appfitness.dominio.dieta;

import br.com.appfitness.dominio.alimento.TipoRefeicao;

import java.util.List;

public record RefeicaoSugerida(TipoRefeicao tipo, List<ItemRefeicao> itens, int kcalMeta) {

    public RefeicaoSugerida {
        itens = List.copyOf(itens);
    }

    public int kcal() {
        return (int) Math.round(itens.stream().mapToDouble(ItemRefeicao::kcal).sum());
    }

    public int proteina() {
        return (int) Math.round(itens.stream().mapToDouble(ItemRefeicao::proteina).sum());
    }
}
