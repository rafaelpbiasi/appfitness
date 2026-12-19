package br.com.appfitness.adaptador.catalogo;

import br.com.appfitness.dominio.alimento.Alimento;
import br.com.appfitness.dominio.exercicio.Exercicio;

import java.util.List;

public final class CatalogosParaTeste {
    private CatalogosParaTeste() {
    }

    public static List<Alimento> alimentos() {
        return new CsvCatalogoAlimentos().todos();
    }

    public static List<Exercicio> exercicios() {
        return new CsvCatalogoExercicios().todos();
    }
}
