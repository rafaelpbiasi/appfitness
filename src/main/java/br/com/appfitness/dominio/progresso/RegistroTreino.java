package br.com.appfitness.dominio.progresso;

import java.time.LocalDate;

public record RegistroTreino(Long id, LocalDate data, String nomeTreino) {
}
