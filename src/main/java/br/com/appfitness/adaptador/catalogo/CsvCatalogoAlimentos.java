package br.com.appfitness.adaptador.catalogo;

import br.com.appfitness.aplicacao.porta.CatalogoAlimentos;
import br.com.appfitness.dominio.alimento.Alimento;
import br.com.appfitness.dominio.alimento.CategoriaAlimento;
import br.com.appfitness.dominio.alimento.OrigemAlimento;
import br.com.appfitness.dominio.alimento.TipoRefeicao;
import br.com.appfitness.dominio.perfil.Alergeno;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
class CsvCatalogoAlimentos implements CatalogoAlimentos {

    static final String ARQUIVO = "catalogo/alimentos-taco.csv";

    private final List<Alimento> alimentos = LeitorCsv.ler(ARQUIVO, c -> new Alimento(
            c[0], c[1], CategoriaAlimento.valueOf(c[2]),
            Double.parseDouble(c[3]), Double.parseDouble(c[4]), Double.parseDouble(c[5]), Double.parseDouble(c[6]),
            LeitorCsv.enums(c[7], Alergeno.class),
            OrigemAlimento.valueOf(c[8]),
            LeitorCsv.enums(c[9], TipoRefeicao.class),
            Integer.parseInt(c[10]), Integer.parseInt(c[11]), Integer.parseInt(c[12]),
            c[13], Integer.parseInt(c[14])));

    @Override
    public List<Alimento> todos() {
        return alimentos;
    }
}
