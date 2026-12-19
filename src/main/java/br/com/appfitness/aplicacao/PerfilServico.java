package br.com.appfitness.aplicacao;

import br.com.appfitness.aplicacao.porta.PerfilRepositorio;
import br.com.appfitness.aplicacao.porta.PesoRepositorio;
import br.com.appfitness.dominio.calculo.CalculadoraNutricional;
import br.com.appfitness.dominio.calculo.MetaNutricional;
import br.com.appfitness.dominio.perfil.Perfil;
import br.com.appfitness.dominio.progresso.RegistroPeso;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;

public class PerfilServico {

    private final PerfilRepositorio perfis;
    private final PesoRepositorio pesos;
    private final CalculadoraNutricional calculadora;
    private final Clock relogio;

    public PerfilServico(PerfilRepositorio perfis, PesoRepositorio pesos, CalculadoraNutricional calculadora,
                         Clock relogio) {
        this.perfis = perfis;
        this.pesos = pesos;
        this.calculadora = calculadora;
        this.relogio = relogio;
    }

    public Optional<Perfil> buscar() {
        return perfis.buscar();
    }

    public Perfil exigir() {
        return perfis.buscar().orElseThrow(PerfilNaoCadastradoException::new);
    }

    /** Salva o perfil e registra o peso informado como o peso de hoje. */
    public void salvar(Perfil perfil) {
        perfis.salvar(perfil);
        pesos.salvar(LocalDate.now(relogio), perfil.pesoKg());
    }

    public double pesoAtual() {
        return pesos.ultimo().map(RegistroPeso::pesoKg).orElseGet(() -> exigir().pesoKg());
    }

    public MetaNutricional meta() {
        return calculadora.calcular(exigir(), pesoAtual());
    }
}
