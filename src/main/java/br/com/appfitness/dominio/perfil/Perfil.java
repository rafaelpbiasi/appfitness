package br.com.appfitness.dominio.perfil;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Dados informados pela pessoa. Regras de faixa ficam aqui para valerem em qualquer entrada
 * (web, testes ou uma futura API).
 */
public record Perfil(
        String nome,
        int idade,
        Sexo sexo,
        double alturaCm,
        double pesoKg,
        NivelAtividade nivelAtividade,
        Objetivo objetivo,
        PreferenciaAlimentar preferencia,
        Set<Alergeno> alergias,
        List<String> alimentosEvitar,
        int diasTreino,
        LocalTreino localTreino,
        Experiencia experiencia) {

    public static final int IDADE_MINIMA = 18;
    public static final int IDADE_MAXIMA = 100;

    public Perfil {
        nome = nome == null ? "" : nome.strip();
        Objects.requireNonNull(sexo, "sexo");
        Objects.requireNonNull(nivelAtividade, "nivelAtividade");
        Objects.requireNonNull(objetivo, "objetivo");
        Objects.requireNonNull(preferencia, "preferencia");
        Objects.requireNonNull(localTreino, "localTreino");
        Objects.requireNonNull(experiencia, "experiencia");
        exigirFaixa("idade", idade, IDADE_MINIMA, IDADE_MAXIMA);
        exigirFaixa("altura", alturaCm, 120, 230);
        exigirFaixa("peso", pesoKg, 30, 300);
        exigirFaixa("dias de treino", diasTreino, 2, 6);
        alergias = alergias == null || alergias.isEmpty() ? Set.of() : Set.copyOf(EnumSet.copyOf(alergias));
        alimentosEvitar = alimentosEvitar == null ? List.of() : alimentosEvitar.stream()
                .map(s -> s == null ? "" : s.strip().toLowerCase(Locale.ROOT))
                .filter(s -> !s.isEmpty())
                .distinct()
                .toList();
    }

    public double alturaM() {
        return alturaCm / 100.0;
    }

    private static void exigirFaixa(String campo, double valor, double min, double max) {
        if (valor < min || valor > max) {
            throw new IllegalArgumentException(
                    "%s fora da faixa permitida (%s a %s)".formatted(campo, fmt(min), fmt(max)));
        }
    }

    private static String fmt(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.valueOf(v);
    }
}
