package br.com.appfitness.adaptador.web;

import br.com.appfitness.aplicacao.PerfilServico;
import br.com.appfitness.dominio.perfil.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/perfil")
class PerfilController {

    private final PerfilServico perfis;

    PerfilController(PerfilServico perfis) {
        this.perfis = perfis;
    }

    @ModelAttribute
    void opcoes(Model model) {
        model.addAttribute("pagina", "perfil");
        model.addAttribute("sexos", Sexo.values());
        model.addAttribute("niveis", NivelAtividade.values());
        model.addAttribute("objetivos", Objetivo.values());
        model.addAttribute("preferencias", PreferenciaAlimentar.values());
        model.addAttribute("alergenos", Alergeno.values());
        model.addAttribute("locais", LocalTreino.values());
        model.addAttribute("experiencias", Experiencia.values());
        model.addAttribute("novo", perfis.buscar().isEmpty());
    }

    @GetMapping
    String formulario(Model model) {
        model.addAttribute("form", perfis.buscar().map(PerfilForm::de).orElseGet(PerfilForm::new));
        return "perfil";
    }

    @PostMapping
    String salvar(@Valid @ModelAttribute("form") PerfilForm form, BindingResult erros, RedirectAttributes flash) {
        if (erros.hasErrors()) {
            return "perfil";
        }
        try {
            perfis.salvar(form.paraPerfil());
        } catch (IllegalArgumentException e) {
            erros.reject("perfil.invalido", e.getMessage());
            return "perfil";
        }
        flash.addFlashAttribute("mensagem", "Perfil salvo. Suas sugestões foram atualizadas.");
        return "redirect:/";
    }
}
