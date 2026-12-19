package br.com.appfitness.dominio.perfil;

/** Alergias e intolerâncias que tiram um alimento das sugestões. */
public enum Alergeno {
    LACTOSE("Lactose / leite"),
    GLUTEN("Glúten"),
    OVO("Ovo"),
    AMENDOIM("Amendoim"),
    CASTANHAS("Castanhas"),
    PEIXE("Peixe"),
    FRUTOS_DO_MAR("Frutos do mar"),
    SOJA("Soja");

    private final String rotulo;

    Alergeno(String rotulo) {
        this.rotulo = rotulo;
    }

    public String rotulo() {
        return rotulo;
    }
}
