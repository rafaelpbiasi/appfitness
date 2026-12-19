package br.com.appfitness.adaptador.persistencia;

import br.com.appfitness.aplicacao.porta.PesoRepositorio;
import br.com.appfitness.dominio.progresso.RegistroPeso;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
class JdbcPesoRepositorio implements PesoRepositorio {

    private static final RowMapper<RegistroPeso> MAPA = (rs, n) ->
            new RegistroPeso(rs.getLong("id"), rs.getObject("dia", LocalDate.class), rs.getDouble("peso_kg"));

    private final JdbcClient jdbc;

    JdbcPesoRepositorio(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void salvar(LocalDate data, double pesoKg) {
        jdbc.sql("MERGE INTO registro_peso (dia, peso_kg) KEY (dia) VALUES (?, ?)")
                .params(data, pesoKg)
                .update();
    }

    @Override
    public List<RegistroPeso> listar() {
        return jdbc.sql("SELECT * FROM registro_peso ORDER BY dia").query(MAPA).list();
    }

    @Override
    public List<RegistroPeso> listarEntre(LocalDate inicio, LocalDate fim) {
        return jdbc.sql("SELECT * FROM registro_peso WHERE dia BETWEEN ? AND ? ORDER BY dia")
                .params(inicio, fim)
                .query(MAPA)
                .list();
    }

    @Override
    public Optional<RegistroPeso> ultimo() {
        return jdbc.sql("SELECT * FROM registro_peso ORDER BY dia DESC LIMIT 1").query(MAPA).optional();
    }

    @Override
    public void excluir(long id) {
        jdbc.sql("DELETE FROM registro_peso WHERE id = ?").param(id).update();
    }
}
