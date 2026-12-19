package br.com.appfitness.dominio.alimento;

public enum TipoRefeicao {
    CAFE("Café da manhã", 0.25),
    ALMOCO("Almoço", 0.35),
    LANCHE("Lanche da tarde", 0.15),
    JANTAR("Jantar", 0.25);

    private final String rotulo;
    /** Parte das calorias e da proteína do dia que vai para esta refeição. */
    private final double fracaoDoDia;

    TipoRefeicao(String rotulo, double fracaoDoDia) {
        this.rotulo = rotulo;
        this.fracaoDoDia = fracaoDoDia;
    }

    public String rotulo() {
        return rotulo;
    }

    public double fracaoDoDia() {
        return fracaoDoDia;
    }
}
