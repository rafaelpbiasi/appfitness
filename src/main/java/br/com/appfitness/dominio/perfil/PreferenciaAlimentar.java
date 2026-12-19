package br.com.appfitness.dominio.perfil;

public enum PreferenciaAlimentar {
    ONIVORO("Como de tudo"),
    VEGETARIANO("Vegetariano (sem carnes, com ovos e laticínios)"),
    VEGANO("Vegano (nada de origem animal)");

    private final String rotulo;

    PreferenciaAlimentar(String rotulo) {
        this.rotulo = rotulo;
    }

    public String rotulo() {
        return rotulo;
    }
}
