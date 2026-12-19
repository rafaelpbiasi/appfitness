package br.com.appfitness.adaptador.web;

import br.com.appfitness.aplicacao.ProgressoServico;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

@Controller
class ResumoController {

    private static final DateTimeFormatter MES_ANO =
            DateTimeFormatter.ofPattern("MMMM 'de' yyyy", Locale.of("pt", "BR"));

    private final ProgressoServico progresso;

    ResumoController(ProgressoServico progresso) {
        this.progresso = progresso;
    }

    @GetMapping("/resumo")
    String resumo(@RequestParam(required = false) String mes, Model model) {
        YearMonth atual = YearMonth.from(progresso.hoje());
        YearMonth escolhido;
        try {
            escolhido = mes == null ? atual : YearMonth.parse(mes);
        } catch (DateTimeParseException e) {
            escolhido = atual;
        }
        if (escolhido.isAfter(atual)) {
            escolhido = atual;
        }
        model.addAttribute("pagina", "resumo");
        model.addAttribute("resumo", progresso.resumo(escolhido));
        String titulo = MES_ANO.format(escolhido);
        model.addAttribute("titulo", Character.toUpperCase(titulo.charAt(0)) + titulo.substring(1));
        model.addAttribute("anterior", escolhido.minusMonths(1));
        model.addAttribute("seguinte", escolhido.equals(atual) ? null : escolhido.plusMonths(1));
        return "resumo";
    }
}
