package br.com.appfitness.dominio;

import br.com.appfitness.adaptador.catalogo.CatalogosParaTeste;
import br.com.appfitness.dominio.alimento.Alimento;
import br.com.appfitness.dominio.exercicio.Exercicio;

import java.util.List;

/** Usa os CSVs reais, para os testes pegarem erro nos dados também. */
final class Catalogos {
    private Catalogos() {
    }

    static List<Alimento> alimentos() {
        return CatalogosParaTeste.alimentos();
    }

    static List<Exercicio> exercicios() {
        return CatalogosParaTeste.exercicios();
    }
}
