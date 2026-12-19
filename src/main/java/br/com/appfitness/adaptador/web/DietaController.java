package br.com.appfitness.adaptador.web;

import br.com.appfitness.aplicacao.DietaServico;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
class DietaController {

    private final DietaServico dietas;

    DietaController(DietaServico dietas) {
        this.dietas = dietas;
    }

    @GetMapping("/dieta")
    String dieta(@RequestParam(name = "v", defaultValue = "0") int variacao, Model model) {
        int v = Math.floorMod(variacao, 1000);
        model.addAttribute("pagina", "dieta");
        model.addAttribute("plano", dietas.sugerir(v));
        model.addAttribute("variacao", v);
        return "dieta";
    }
}
