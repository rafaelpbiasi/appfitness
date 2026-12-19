package br.com.appfitness.dominio.perfil;

public enum Experiencia {
    INICIANTE("Iniciante (menos de 6 meses)", 5),
    INTERMEDIARIO("Intermediário (6 meses a 2 anos)", 6),
    AVANCADO("Avançado (mais de 2 anos)", 7);

    private final String rotulo;
    private final int maxExerciciosPorDia;

    Experiencia(String rotulo, int maxExerciciosPorDia) {
        this.rotulo = rotulo;
        this.maxExerciciosPorDia = maxExerciciosPorDia;
    }

    public String rotulo() {
        return rotulo;
    }

    public int maxExerciciosPorDia() {
        return maxExerciciosPorDia;
    }
}
