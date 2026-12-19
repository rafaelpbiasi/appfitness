package br.com.appfitness.dominio.calculo;

import br.com.appfitness.dominio.perfil.Perfil;
import br.com.appfitness.dominio.perfil.Sexo;

/**
 * Estimativas usando Mifflin-St Jeor para a taxa metabólica basal, fator de atividade para o
 * gasto diário e ajuste conforme o objetivo.
 */
public class CalculadoraNutricional {

    static final int PISO_FEMININO = 1200;
    static final int PISO_MASCULINO = 1500;
    static final double FRACAO_GORDURA = 0.25;
    static final double GORDURA_MINIMA_POR_KG = 0.6;
    static final int AGUA_ML_POR_KG = 35;

    public MetaNutricional calcular(Perfil perfil, double pesoAtualKg) {
        double altura = perfil.alturaCm();
        double tmb = 10 * pesoAtualKg + 6.25 * altura - 5 * perfil.idade()
                + (perfil.sexo() == Sexo.MASCULINO ? 5 : -161);
        double gasto = tmb * perfil.nivelAtividade().fator();

        int piso = perfil.sexo() == Sexo.MASCULINO ? PISO_MASCULINO : PISO_FEMININO;
        double alvo = gasto * perfil.objetivo().fatorCalorico();
        boolean noPiso = alvo < piso;
        double calorias = Math.max(alvo, piso);

        double imc = pesoAtualKg / (perfil.alturaM() * perfil.alturaM());
        // Com IMC acima de 30, proteína é calculada sobre o peso equivalente a IMC 25,
        // para não superestimar a necessidade.
        double pesoReferencia = imc > 30 ? 25 * perfil.alturaM() * perfil.alturaM() : pesoAtualKg;

        double proteina = perfil.objetivo().proteinaPorKg() * pesoReferencia;
        double gordura = Math.max(calorias * FRACAO_GORDURA / 9, GORDURA_MINIMA_POR_KG * pesoReferencia);
        double carboidrato = Math.max(0, (calorias - proteina * 4 - gordura * 9) / 4);

        return new MetaNutricional(
                (int) Math.round(tmb),
                (int) Math.round(gasto),
                arredondar(calorias, 10),
                (int) Math.round(proteina),
                (int) Math.round(carboidrato),
                (int) Math.round(gordura),
                Math.round(imc * 10) / 10.0,
                classificarImc(imc),
                arredondar(pesoAtualKg * AGUA_ML_POR_KG, 50),
                noPiso);
    }

    static String classificarImc(double imc) {
        if (imc < 18.5) return "Abaixo do peso";
        if (imc < 25) return "Peso adequado";
        if (imc < 30) return "Sobrepeso";
        return "Obesidade";
    }

    private static int arredondar(double valor, int passo) {
        return (int) (Math.round(valor / passo) * passo);
    }
}
