package br.com.appfitness.dominio.progresso;

import java.time.YearMonth;
import java.util.List;

/**
 * @param pesoInicial nulo quando não houve registro no mês
 */
public record ResumoMensal(
        YearMonth mes,
        Double pesoInicial,
        Double pesoFinal,
        Double variacaoKg,
        Double mediaKg,
        int registrosPeso,
        int treinosFeitos,
        int treinosPlanejados,
        List<String> destaques,
        String proximoPasso) {

    public ResumoMensal {
        destaques = List.copyOf(destaques);
    }

    public int aderenciaTreinoPct() {
        return treinosPlanejados == 0 ? 0 : Math.min(100, Math.round(treinosFeitos * 100f / treinosPlanejados));
    }

    public boolean temPeso() {
        return registrosPeso > 0;
    }
}
