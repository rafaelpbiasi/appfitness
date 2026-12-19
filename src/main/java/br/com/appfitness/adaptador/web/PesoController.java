package br.com.appfitness.adaptador.web;

import br.com.appfitness.aplicacao.ProgressoServico;
import br.com.appfitness.dominio.progresso.RegistroPeso;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
class PesoController {

    private final ProgressoServico progresso;

    PesoController(ProgressoServico progresso) {
        this.progresso = progresso;
    }

    @GetMapping("/peso")
    String peso(Model model) {
        List<RegistroPeso> historico = progresso.historico();
        model.addAttribute("pagina", "peso");
        model.addAttribute("historico", historico.reversed());
        model.addAttribute("grafico", GraficoPeso.svg(historico));
        model.addAttribute("hoje", progresso.hoje());
        return "peso";
    }

    @PostMapping("/peso")
    String registrar(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
                     @RequestParam String peso, RedirectAttributes flash) {
        try {
            double valor = Double.parseDouble(peso.strip().replace(',', '.'));
            progresso.registrarPeso(data, valor);
            flash.addFlashAttribute("mensagem", "Peso registrado.");
        } catch (NumberFormatException e) {
            flash.addFlashAttribute("erro", "Digite o peso em kg, por exemplo 72,5.");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/peso";
    }

    @PostMapping("/peso/{id}/excluir")
    String excluir(@PathVariable long id, RedirectAttributes flash) {
        progresso.excluirPeso(id);
        flash.addFlashAttribute("mensagem", "Registro excluído.");
        return "redirect:/peso";
    }
}
