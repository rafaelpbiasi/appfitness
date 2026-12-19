package br.com.appfitness.dominio.progresso;

import br.com.appfitness.dominio.perfil.Objetivo;
import br.com.appfitness.dominio.perfil.Perfil;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class CalculadoraResumo {

    /** Perda acima disso em um mês merece conversa com profissional. */
    static final double PERDA_RAPIDA_KG_MES = 4.0;

    /**
     * @param hoje usado para não contar como "planejados" os dias que ainda não chegaram
     */
    public ResumoMensal resumir(YearMonth mes, Perfil perfil, List<RegistroPeso> pesosDoMes,
                                List<RegistroTreino> treinosDoMes, LocalDate hoje) {
        List<RegistroPeso> pesos = pesosDoMes.stream()
                .filter(p -> YearMonth.from(p.data()).equals(mes))
                .sorted(Comparator.comparing(RegistroPeso::data))
                .toList();
        long treinos = treinosDoMes.stream().filter(t -> YearMonth.from(t.data()).equals(mes)).count();

        int diasConsiderados = diasConsiderados(mes, hoje);
        int planejados = (int) Math.round(perfil.diasTreino() * diasConsiderados / 7.0);

        Double inicial = null, fin = null, variacao = null, media = null;
        List<String> destaques = new ArrayList<>();
        if (!pesos.isEmpty()) {
            inicial = pesos.getFirst().pesoKg();
            fin = pesos.getLast().pesoKg();
            variacao = arred(fin - inicial);
            media = arred(pesos.stream().mapToDouble(RegistroPeso::pesoKg).average().orElse(0));
            destaques.add(avaliarPeso(perfil.objetivo(), variacao, pesos.size()));
        } else {
            destaques.add("Nenhum peso registrado neste mês.");
        }
        if (planejados > 0) {
            int pct = Math.min(100, Math.round(treinos * 100f / planejados));
            destaques.add("Treinos: %d de %d planejados (%d%%).".formatted(treinos, planejados, pct));
        }

        return new ResumoMensal(mes, inicial, fin, variacao, media, pesos.size(), (int) treinos, planejados,
                destaques, proximoPasso(perfil, pesos.size(), treinos, planejados, variacao));
    }

    private static int diasConsiderados(YearMonth mes, LocalDate hoje) {
        YearMonth atual = YearMonth.from(hoje);
        if (mes.isAfter(atual)) return 0;
        if (mes.equals(atual)) return hoje.getDayOfMonth();
        return mes.lengthOfMonth();
    }

    private static String avaliarPeso(Objetivo objetivo, double variacao, int registros) {
        if (registros < 2) {
            return "Só um registro de peso: registre ao menos uma vez por semana para ver a tendência.";
        }
        String mudou = variacao == 0 ? "O peso ficou estável"
                : "O peso %s %s kg".formatted(variacao < 0 ? "caiu" : "subiu", fmt(Math.abs(variacao)));
        boolean naDirecao = switch (objetivo) {
            case PERDER_GORDURA -> variacao < 0;
            case GANHAR_MASSA -> variacao > 0;
            case MANTER -> Math.abs(variacao) <= 1.0;
        };
        if (objetivo == Objetivo.PERDER_GORDURA && variacao < -PERDA_RAPIDA_KG_MES) {
            return mudou + ": queda rápida. Vale conversar com um nutricionista.";
        }
        return mudou + (naDirecao ? ", na direção do seu objetivo." : ", fora da direção do seu objetivo.");
    }

    private static String proximoPasso(Perfil perfil, int registros, long treinos, int planejados, Double variacao) {
        if (registros < 4) {
            return "Registre seu peso uma vez por semana, no mesmo dia e horário, em jejum.";
        }
        if (planejados > 0 && treinos < planejados * 0.6) {
            return "Foque na regularidade: tente cumprir pelo menos %d treinos por semana."
                    .formatted(Math.max(2, perfil.diasTreino() - 1));
        }
        if (variacao != null) {
            boolean parado = Math.abs(variacao) < 0.3;
            if (parado && perfil.objetivo() != Objetivo.MANTER) {
                return "O peso não mudou no mês. Revise as porções com um nutricionista antes de mudar a meta.";
            }
        }
        return "Mantenha a rotina e aumente a carga dos exercícios aos poucos.";
    }

    private static double arred(double v) {
        return Math.round(v * 10) / 10.0;
    }

    private static String fmt(double v) {
        return String.valueOf(arred(v)).replace('.', ',');
    }
}
