package br.com.appfitness.adaptador.web;

import br.com.appfitness.aplicacao.PerfilServico;
import br.com.appfitness.aplicacao.ProgressoServico;
import br.com.appfitness.aplicacao.TreinoServico;
import br.com.appfitness.dominio.perfil.Perfil;
import br.com.appfitness.dominio.progresso.RegistroPeso;
import br.com.appfitness.dominio.treino.PlanoTreino;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Optional;

@Controller
class InicioController {

    private final PerfilServico perfis;
    private final TreinoServico treinos;
    private final ProgressoServico progresso;

    InicioController(PerfilServico perfis, TreinoServico treinos, ProgressoServico progresso) {
        this.perfis = perfis;
        this.treinos = treinos;
        this.progresso = progresso;
    }

    @GetMapping("/")
    String inicio(Model model) {
        Optional<Perfil> perfil = perfis.buscar();
        if (perfil.isEmpty()) {
            return "redirect:/perfil";
        }
        PlanoTreino plano = treinos.plano();
        List<RegistroPeso> historico = progresso.historico();

        model.addAttribute("pagina", "inicio");
        model.addAttribute("perfil", perfil.get());
        model.addAttribute("meta", perfis.meta());
        model.addAttribute("pesoAtual", perfis.pesoAtual());
        model.addAttribute("variacaoTotal", historico.size() < 2 ? null
                : Math.round((historico.getLast().pesoKg() - historico.getFirst().pesoKg()) * 10) / 10.0);
        model.addAttribute("proximoTreino", treinos.proximo(plano));
        model.addAttribute("treinosSemana", treinos.daSemana().size());
        model.addAttribute("diasTreino", perfil.get().diasTreino());
        return "inicio";
    }
}
