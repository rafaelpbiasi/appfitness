package br.com.appfitness.aplicacao;

import br.com.appfitness.aplicacao.porta.PesoRepositorio;
import br.com.appfitness.aplicacao.porta.TreinoRealizadoRepositorio;
import br.com.appfitness.dominio.progresso.CalculadoraResumo;
import br.com.appfitness.dominio.progresso.RegistroPeso;
import br.com.appfitness.dominio.progresso.ResumoMensal;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public class ProgressoServico {

    private final PesoRepositorio pesos;
    private final TreinoRealizadoRepositorio treinos;
    private final PerfilServico perfis;
    private final CalculadoraResumo calculadora;
    private final Clock relogio;

    public ProgressoServico(PesoRepositorio pesos, TreinoRealizadoRepositorio treinos, PerfilServico perfis,
                            CalculadoraResumo calculadora, Clock relogio) {
        this.pesos = pesos;
        this.treinos = treinos;
        this.perfis = perfis;
        this.calculadora = calculadora;
        this.relogio = relogio;
    }

    public void registrarPeso(LocalDate data, double pesoKg) {
        LocalDate hoje = hoje();
        if (data.isAfter(hoje)) {
            throw new IllegalArgumentException("A data não pode ser no futuro.");
        }
        new RegistroPeso(null, data, pesoKg); // valida a faixa
        pesos.salvar(data, pesoKg);
    }

    public void excluirPeso(long id) {
        pesos.excluir(id);
    }

    public List<RegistroPeso> historico() {
        return pesos.listar();
    }

    public ResumoMensal resumo(YearMonth mes) {
        LocalDate inicio = mes.atDay(1);
        LocalDate fim = mes.atEndOfMonth();
        return calculadora.resumir(mes, perfis.exigir(), pesos.listarEntre(inicio, fim),
                treinos.listarEntre(inicio, fim), hoje());
    }

    public LocalDate hoje() {
        return LocalDate.now(relogio);
    }
}
