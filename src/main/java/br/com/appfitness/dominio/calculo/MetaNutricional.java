package br.com.appfitness.dominio.calculo;

/**
 * Resultado do cálculo diário. Todos os valores são estimativas para orientar a sugestão,
 * não uma prescrição.
 */
public record MetaNutricional(
        int taxaMetabolicaBasal,
        int gastoDiario,
        int calorias,
        int proteinaG,
        int carboidratoG,
        int gorduraG,
        double imc,
        String classificacaoImc,
        int aguaMl,
        boolean caloriasNoPisoMinimo) {
}
