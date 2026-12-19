package br.com.appfitness.aplicacao;

import br.com.appfitness.aplicacao.porta.CatalogoAlimentos;
import br.com.appfitness.dominio.dieta.GeradorDieta;
import br.com.appfitness.dominio.dieta.PlanoAlimentar;

public class DietaServico {

    private final PerfilServico perfis;
    private final CatalogoAlimentos alimentos;
    private final GeradorDieta gerador;

    public DietaServico(PerfilServico perfis, CatalogoAlimentos alimentos, GeradorDieta gerador) {
        this.perfis = perfis;
        this.alimentos = alimentos;
        this.gerador = gerador;
    }

    public PlanoAlimentar sugerir(int variacao) {
        return gerador.gerar(perfis.exigir(), perfis.meta(), alimentos.todos(), variacao);
    }
}
