package br.com.appfitness.aplicacao.porta;

import br.com.appfitness.dominio.exercicio.Exercicio;

import java.util.List;

public interface CatalogoExercicios {
    List<Exercicio> todos();
}
