package br.com.appfitness.dominio.perfil;

/** Fatores de atividade usados para estimar o gasto energético diário. */
public enum NivelAtividade {
    SEDENTARIO("Sedentário (pouco ou nenhum exercício)", 1.2),
    LEVE("Leve (1 a 3 dias por semana)", 1.375),
    MODERADO("Moderado (3 a 5 dias por semana)", 1.55),
    INTENSO("Intenso (6 a 7 dias por semana)", 1.725),
    MUITO_INTENSO("Muito intenso (treino pesado ou trabalho físico)", 1.9);

    private final String rotulo;
    private final double fator;

    NivelAtividade(String rotulo, double fator) {
        this.rotulo = rotulo;
        this.fator = fator;
    }

    public String rotulo() {
        return rotulo;
    }

    public double fator() {
        return fator;
    }
}
