package br.com.appfitness.adaptador.web;

import br.com.appfitness.aplicacao.TreinoServico;
import br.com.appfitness.dominio.treino.PlanoTreino;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
class TreinoController {

    private final TreinoServico treinos;

    TreinoController(TreinoServico treinos) {
        this.treinos = treinos;
    }

    @GetMapping("/treino")
    String treino(Model model) {
        PlanoTreino plano = treinos.plano();
        model.addAttribute("pagina", "treino");
        model.addAttribute("plano", plano);
        model.addAttribute("proximo", treinos.proximo(plano));
        model.addAttribute("feitosSemana", treinos.daSemana());
        return "treino";
    }

    @PostMapping("/treino/concluir")
    String concluir(@RequestParam String nome, RedirectAttributes flash) {
        treinos.concluir(nome);
        flash.addFlashAttribute("mensagem", nome + " registrado. Bom trabalho!");
        return "redirect:/treino";
    }
}
