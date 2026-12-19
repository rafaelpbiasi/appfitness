package br.com.appfitness.aplicacao.porta;

import br.com.appfitness.dominio.alimento.Alimento;

import java.util.List;

public interface CatalogoAlimentos {
    List<Alimento> todos();
}
