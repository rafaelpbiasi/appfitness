package br.com.appfitness.adaptador.persistencia;

import br.com.appfitness.aplicacao.porta.TreinoRealizadoRepositorio;
import br.com.appfitness.dominio.progresso.RegistroTreino;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
class JdbcTreinoRealizadoRepositorio implements TreinoRealizadoRepositorio {

    private final JdbcClient jdbc;

    JdbcTreinoRealizadoRepositorio(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void registrar(LocalDate data, String nomeTreino) {
        jdbc.sql("INSERT INTO registro_treino (dia, nome_treino) VALUES (?, ?)")
                .params(data, nomeTreino)
                .update();
    }

    @Override
    public List<RegistroTreino> listarEntre(LocalDate inicio, LocalDate fim) {
        return jdbc.sql("SELECT * FROM registro_treino WHERE dia BETWEEN ? AND ? ORDER BY dia, id")
                .params(inicio, fim)
                .query((rs, n) -> new RegistroTreino(rs.getLong("id"), rs.getObject("dia", LocalDate.class),
                        rs.getString("nome_treino")))
                .list();
    }
}
