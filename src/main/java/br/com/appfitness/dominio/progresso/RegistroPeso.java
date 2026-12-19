package br.com.appfitness.dominio.progresso;

import java.time.LocalDate;
import java.util.Objects;

public record RegistroPeso(Long id, LocalDate data, double pesoKg) {

    public RegistroPeso {
        Objects.requireNonNull(data, "data");
        if (pesoKg < 30 || pesoKg > 300) {
            throw new IllegalArgumentException("peso fora da faixa permitida (30 a 300 kg)");
        }
    }
}
