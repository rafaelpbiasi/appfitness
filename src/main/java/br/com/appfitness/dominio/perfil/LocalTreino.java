package br.com.appfitness.dominio.perfil;

public enum LocalTreino {
    ACADEMIA("Academia"),
    CASA("Em casa (peso do corpo e objetos simples)");

    private final String rotulo;

    LocalTreino(String rotulo) {
        this.rotulo = rotulo;
    }

    public String rotulo() {
        return rotulo;
    }
}
