package br.com.appfitness.adaptador.web;

import br.com.appfitness.aplicacao.PerfilNaoCadastradoException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
class TratamentoErros {

    @ExceptionHandler(PerfilNaoCadastradoException.class)
    String semPerfil() {
        return "redirect:/perfil";
    }
}
