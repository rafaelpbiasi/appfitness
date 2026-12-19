package br.com.appfitness.dominio.perfil;

public enum Sexo {
    MASCULINO("Masculino"),
    FEMININO("Feminino");

    private final String rotulo;

    Sexo(String rotulo) {
        this.rotulo = rotulo;
    }

    public String rotulo() {
        return rotulo;
    }
}
