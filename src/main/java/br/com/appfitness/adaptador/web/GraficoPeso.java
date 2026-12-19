package br.com.appfitness.adaptador.web;

import br.com.appfitness.dominio.progresso.RegistroPeso;

import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

/**
 * Gera o gráfico de peso como SVG no servidor: sem biblioteca JavaScript, funciona offline e no
 * celular. O texto vem só de números e datas formatados aqui, então é seguro inserir sem escape.
 */
final class GraficoPeso {

    private static final int LARGURA = 400;
    private static final int ALTURA = 220;
    private static final int MARGEM_ESQ = 44;
    private static final int MARGEM_DIR = 16;
    private static final int MARGEM_TOPO = 16;
    private static final int MARGEM_BASE = 30;
    private static final DateTimeFormatter DIA_MES = DateTimeFormatter.ofPattern("dd/MM");

    private GraficoPeso() {
    }

    static String svg(List<RegistroPeso> registros) {
        if (registros.size() < 2) {
            return "";
        }
        var primeiro = registros.getFirst().data();
        var ultimo = registros.getLast().data();
        long dias = Math.max(1, ChronoUnit.DAYS.between(primeiro, ultimo));

        double min = registros.stream().mapToDouble(RegistroPeso::pesoKg).min().orElseThrow();
        double max = registros.stream().mapToDouble(RegistroPeso::pesoKg).max().orElseThrow();
        double folga = Math.max(0.5, (max - min) * 0.15);
        double base = Math.floor(min - folga);
        double topo = Math.ceil(max + folga);

        int largUtil = LARGURA - MARGEM_ESQ - MARGEM_DIR;
        int altUtil = ALTURA - MARGEM_TOPO - MARGEM_BASE;

        StringBuilder pontos = new StringBuilder();
        StringBuilder circulos = new StringBuilder();
        for (RegistroPeso r : registros) {
            double x = MARGEM_ESQ + largUtil * ChronoUnit.DAYS.between(primeiro, r.data()) / (double) dias;
            double y = MARGEM_TOPO + altUtil * (topo - r.pesoKg()) / (topo - base);
            pontos.append(num(x)).append(',').append(num(y)).append(' ');
            circulos.append("<circle cx=\"%s\" cy=\"%s\" r=\"4\" class=\"ponto\"><title>%s: %s kg</title></circle>"
                    .formatted(num(x), num(y), r.data().format(DIA_MES), kg(r.pesoKg())));
        }

        StringBuilder grade = new StringBuilder();
        for (int i = 0; i <= 4; i++) {
            double valor = base + (topo - base) * i / 4;
            double y = MARGEM_TOPO + altUtil * (1 - i / 4.0);
            grade.append("<line x1=\"%d\" x2=\"%d\" y1=\"%s\" y2=\"%s\" class=\"grade\"/>"
                    .formatted(MARGEM_ESQ, LARGURA - MARGEM_DIR, num(y), num(y)));
            grade.append("<text x=\"%d\" y=\"%s\" class=\"eixo\" text-anchor=\"end\">%s</text>"
                    .formatted(MARGEM_ESQ - 6, num(y + 4), kg(valor)));
        }

        return """
                <svg viewBox="0 0 %d %d" class="grafico" role="img" aria-label="Gráfico de peso de %s a %s">\
                %s<polyline points="%s" class="linha"/>%s\
                <text x="%d" y="%d" class="eixo">%s</text>\
                <text x="%d" y="%d" class="eixo" text-anchor="end">%s</text></svg>"""
                .formatted(LARGURA, ALTURA, primeiro.format(DIA_MES), ultimo.format(DIA_MES),
                        grade, pontos.toString().strip(), circulos,
                        MARGEM_ESQ, ALTURA - 8, primeiro.format(DIA_MES),
                        LARGURA - MARGEM_DIR, ALTURA - 8, ultimo.format(DIA_MES));
    }

    private static String num(double v) {
        return String.format(Locale.ROOT, "%.1f", v);
    }

    private static String kg(double v) {
        return String.format(Locale.of("pt", "BR"), "%.1f", v);
    }
}
