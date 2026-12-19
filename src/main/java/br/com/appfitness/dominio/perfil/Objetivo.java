package br.com.appfitness.dominio.perfil;

public enum Objetivo {
    PERDER_GORDURA("Perder gordura", 0.80, 2.0),
    MANTER("Manter o peso", 1.00, 1.6),
    GANHAR_MASSA("Ganhar massa muscular", 1.10, 1.8);

    private final String rotulo;
    /** Multiplicador aplicado ao gasto diário para chegar à meta de calorias. */
    private final double fatorCalorico;
    /** Gramas de proteína por kg de peso de referência. */
    private final double proteinaPorKg;

    Objetivo(String rotulo, double fatorCalorico, double proteinaPorKg) {
        this.rotulo = rotulo;
        this.fatorCalorico = fatorCalorico;
        this.proteinaPorKg = proteinaPorKg;
    }

    public String rotulo() {
        return rotulo;
    }

    public double fatorCalorico() {
        return fatorCalorico;
    }

    public double proteinaPorKg() {
        return proteinaPorKg;
    }
}
