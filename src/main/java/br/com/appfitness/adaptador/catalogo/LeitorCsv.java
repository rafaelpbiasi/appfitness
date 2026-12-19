package br.com.appfitness.adaptador.catalogo;

import org.springframework.core.io.ClassPathResource;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

/** Lê CSV com ';' do classpath, ignorando linhas vazias e comentários (#). */
final class LeitorCsv {

    private LeitorCsv() {
    }

    static <T> List<T> ler(String caminho, Function<String[], T> conversor) {
        try (var leitor = new BufferedReader(new InputStreamReader(
                new ClassPathResource(caminho).getInputStream(), StandardCharsets.UTF_8))) {
            return leitor.lines()
                    .map(String::strip)
                    .filter(l -> !l.isEmpty() && !l.startsWith("#"))
                    .map(l -> {
                        try {
                            return conversor.apply(l.split(";", -1));
                        } catch (RuntimeException e) {
                            throw new IllegalStateException("Linha inválida em " + caminho + ": " + l, e);
                        }
                    })
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static <E extends Enum<E>> Set<E> enums(String valor, Class<E> tipo) {
        if (valor.isBlank()) {
            return EnumSet.noneOf(tipo);
        }
        EnumSet<E> conjunto = EnumSet.noneOf(tipo);
        Arrays.stream(valor.split("\\|")).map(String::strip).forEach(v -> conjunto.add(Enum.valueOf(tipo, v)));
        return conjunto;
    }
}
