package br.com.appfitness.adaptador.catalogo;

import br.com.appfitness.aplicacao.porta.CatalogoExercicios;
import br.com.appfitness.dominio.exercicio.Exercicio;
import br.com.appfitness.dominio.exercicio.GrupoMuscular;
import br.com.appfitness.dominio.perfil.LocalTreino;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
class CsvCatalogoExercicios implements CatalogoExercicios {

    static final String ARQUIVO = "catalogo/exercicios.csv";

    private final List<Exercicio> exercicios = LeitorCsv.ler(ARQUIVO, c -> new Exercicio(
            c[0], c[1], GrupoMuscular.valueOf(c[2]), LeitorCsv.enums(c[3], LocalTreino.class),
            c[4], Boolean.parseBoolean(c[5]), c[6]));

    @Override
    public List<Exercicio> todos() {
        return exercicios;
    }
}
