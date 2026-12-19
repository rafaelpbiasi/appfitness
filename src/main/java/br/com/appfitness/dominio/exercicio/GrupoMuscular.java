package br.com.appfitness.dominio.exercicio;

public enum GrupoMuscular {
    PEITO("Peito"),
    COSTAS("Costas"),
    OMBRO("Ombros"),
    BICEPS("Bíceps"),
    TRICEPS("Tríceps"),
    QUADRICEPS("Quadríceps"),
    POSTERIOR("Posterior de coxa"),
    GLUTEO("Glúteos"),
    PANTURRILHA("Panturrilha"),
    ABDOMEN("Abdômen");

    private final String rotulo;

    GrupoMuscular(String rotulo) {
        this.rotulo = rotulo;
    }

    public String rotulo() {
        return rotulo;
    }
}
