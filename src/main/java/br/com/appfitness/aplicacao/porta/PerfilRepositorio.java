package br.com.appfitness.aplicacao.porta;

import br.com.appfitness.dominio.perfil.Perfil;

import java.util.Optional;

/** Uso local com uma pessoa só: existe no máximo um perfil. */
public interface PerfilRepositorio {
    Optional<Perfil> buscar();

    void salvar(Perfil perfil);
}
