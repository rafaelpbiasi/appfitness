package br.com.appfitness.adaptador.persistencia;

import br.com.appfitness.aplicacao.porta.PerfilRepositorio;
import br.com.appfitness.dominio.perfil.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
class JdbcPerfilRepositorio implements PerfilRepositorio {

    private static final int ID_UNICO = 1;
    private final JdbcClient jdbc;

    JdbcPerfilRepositorio(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Perfil> buscar() {
        return jdbc.sql("SELECT * FROM perfil WHERE id = ?")
                .param(ID_UNICO)
                .query((rs, n) -> mapear(rs))
                .optional();
    }

    @Override
    public void salvar(Perfil p) {
        jdbc.sql("""
                MERGE INTO perfil (id, nome, idade, sexo, altura_cm, peso_kg, nivel_atividade, objetivo,
                                   preferencia, alergias, evitar, dias_treino, local_treino, experiencia, atualizado_em)
                KEY (id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """)
                .params(ID_UNICO, p.nome(), p.idade(), p.sexo().name(), p.alturaCm(), p.pesoKg(),
                        p.nivelAtividade().name(), p.objetivo().name(), p.preferencia().name(),
                        p.alergias().stream().map(Enum::name).sorted().collect(Collectors.joining(",")),
                        String.join(",", p.alimentosEvitar()),
                        p.diasTreino(), p.localTreino().name(), p.experiencia().name(), LocalDateTime.now())
                .update();
    }

    private static Perfil mapear(ResultSet rs) throws SQLException {
        String alergias = rs.getString("alergias");
        Set<Alergeno> conjunto = alergias.isBlank() ? EnumSet.noneOf(Alergeno.class)
                : Arrays.stream(alergias.split(",")).map(Alergeno::valueOf)
                        .collect(Collectors.toCollection(() -> EnumSet.noneOf(Alergeno.class)));
        String evitar = rs.getString("evitar");
        List<String> listaEvitar = evitar.isBlank() ? List.of() : List.of(evitar.split(","));
        return new Perfil(
                rs.getString("nome"),
                rs.getInt("idade"),
                Sexo.valueOf(rs.getString("sexo")),
                rs.getDouble("altura_cm"),
                rs.getDouble("peso_kg"),
                NivelAtividade.valueOf(rs.getString("nivel_atividade")),
                Objetivo.valueOf(rs.getString("objetivo")),
                PreferenciaAlimentar.valueOf(rs.getString("preferencia")),
                conjunto,
                listaEvitar,
                rs.getInt("dias_treino"),
                LocalTreino.valueOf(rs.getString("local_treino")),
                Experiencia.valueOf(rs.getString("experiencia")));
    }
}
