package br.com.appfitness.aplicacao.porta;

import br.com.appfitness.dominio.progresso.RegistroTreino;

import java.time.LocalDate;
import java.util.List;

public interface TreinoRealizadoRepositorio {
    void registrar(LocalDate data, String nomeTreino);

    List<RegistroTreino> listarEntre(LocalDate inicio, LocalDate fim);
}
