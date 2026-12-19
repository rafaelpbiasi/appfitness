package br.com.appfitness.aplicacao.porta;

import br.com.appfitness.dominio.progresso.RegistroPeso;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PesoRepositorio {
    /** Um registro por dia: salvar de novo na mesma data substitui o valor. */
    void salvar(LocalDate data, double pesoKg);

    List<RegistroPeso> listar();

    List<RegistroPeso> listarEntre(LocalDate inicio, LocalDate fim);

    Optional<RegistroPeso> ultimo();

    void excluir(long id);
}
