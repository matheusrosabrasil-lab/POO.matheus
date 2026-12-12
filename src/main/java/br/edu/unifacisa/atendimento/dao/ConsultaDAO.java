
package br.edu.unifacisa.atendimento.dao;

import br.edu.unifacisa.atendimento.db.ConexaoBD;
import br.edu.unifacisa.atendimento.exception.PersistenciaException;
import br.edu.unifacisa.atendimento.model.*;

import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ConsultaDAO implements Dao<Consulta> {

    private static final String SELECT_BASE = """
        SELECT
            c.id AS consulta_id,
            c.data_hora,
            c.status,
            c.observacoes,

            p.id AS paciente_id,
            p.nome AS paciente_nome,
            p.email AS paciente_email,
            p.senha AS paciente_senha,
            p.criado_em AS paciente_criado_em,
            p.cpf AS paciente_cpf,
            p.telefone AS paciente_telefone,

            m.id AS medico_id,
            m.nome AS medico_nome,
            m.email AS medico_email,
            m.senha AS medico_senha,
            m.criado_em AS medico_criado_em,
            m.crm AS medico_crm,
            m.especialidade AS medico_especialidade

        FROM consultas c
        INNER JOIN usuarios p ON c.paciente_id = p.id
        INNER JOIN usuarios m ON c.medico_id = m.id
        """;

    @Override
    public Consulta inserir(Consulta consulta) {
        String sql = """
            INSERT INTO consultas
            (paciente_id, medico_id, data_hora, status, observacoes)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conexao = ConexaoBD.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, consulta.getPaciente().getId());
            stmt.setInt(2, consulta.getMedico().getId());
            stmt.setTimestamp(3, Timestamp.valueOf(consulta.getDataHora()));
            stmt.setString(4, consulta.getStatus().getValorBanco());
            stmt.setString(5, consulta.getObservacoes());

            stmt.executeUpdate();

            try (ResultSet resultado = stmt.getGeneratedKeys()) {
                if (resultado.next()) {
                    consulta.setId(resultado.getInt(1));
                }
            }

            return consulta;

        } catch (SQLException | IOException e) {
            throw new PersistenciaException(
                    "Não foi possível cadastrar a consulta.", e);
        }
    }

    @Override
    public void atualizar(Consulta consulta) {
        String sql = """
            UPDATE consultas
            SET paciente_id = ?, medico_id = ?, data_hora = ?,
                status = ?, observacoes = ?
            WHERE id = ?
            """;

        try (Connection conexao = ConexaoBD.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, consulta.getPaciente().getId());
            stmt.setInt(2, consulta.getMedico().getId());
            stmt.setTimestamp(3, Timestamp.valueOf(consulta.getDataHora()));
            stmt.setString(4, consulta.getStatus().getValorBanco());
            stmt.setString(5, consulta.getObservacoes());
            stmt.setInt(6, consulta.getId());

            if (stmt.executeUpdate() == 0) {
                throw new PersistenciaException(
                        "Consulta não encontrada para atualização.",
                        new SQLException("Nenhum registro atualizado."));
            }

        } catch (SQLException | IOException e) {
            throw new PersistenciaException(
                    "Não foi possível atualizar a consulta.", e);
        }
    }

    @Override
    public void excluir(int id) {
        String sql = "DELETE FROM consultas WHERE id = ?";

        try (Connection conexao = ConexaoBD.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, id);

            if (stmt.executeUpdate() == 0) {
                throw new PersistenciaException(
                        "Consulta não encontrada para exclusão.",
                        new SQLException("Nenhum registro excluído."));
            }

        } catch (SQLException | IOException e) {
            throw new PersistenciaException(
                    "Não foi possível excluir a consulta.", e);
        }
    }

    @Override
    public Optional<Consulta> buscarPorId(int id) {
        String sql = SELECT_BASE + " WHERE c.id = ?";

        try (Connection conexao = ConexaoBD.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet resultado = stmt.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapearConsulta(resultado));
                }
            }

            return Optional.empty();

        } catch (SQLException | IOException e) {
            throw new PersistenciaException(
                    "Não foi possível buscar a consulta.", e);
        }
    }

    @Override
    public List<Consulta> listarTodos() {
        String sql = SELECT_BASE + " ORDER BY c.data_hora";

        return executarLista(sql, stmt -> {});
    }

    public List<Consulta> listarPorMedico(int medicoId) {
        String sql = SELECT_BASE
                + " WHERE c.medico_id = ? ORDER BY c.data_hora";

        return executarLista(sql, stmt -> stmt.setInt(1, medicoId));
    }

    public List<Consulta> listarPorPaciente(int pacienteId) {
        String sql = SELECT_BASE
                + " WHERE c.paciente_id = ? ORDER BY c.data_hora";

        return executarLista(sql, stmt -> stmt.setInt(1, pacienteId));
    }

    public List<Consulta> listarPorData(LocalDate data) {
        String sql = SELECT_BASE
                + " WHERE DATE(c.data_hora) = ? ORDER BY c.data_hora";

        return executarLista(sql, stmt -> stmt.setDate(1, Date.valueOf(data)));
    }

    private List<Consulta> executarLista(
            String sql, Preparador parametros) {

        List<Consulta> consultas = new ArrayList<>();

        try (Connection conexao = ConexaoBD.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            parametros.preparar(stmt);

            try (ResultSet resultado = stmt.executeQuery()) {
                while (resultado.next()) {
                    consultas.add(mapearConsulta(resultado));
                }
            }

            return consultas;

        } catch (SQLException | IOException e) {
            throw new PersistenciaException(
                    "Não foi possível listar as consultas.", e);
        }
    }

    private Consulta mapearConsulta(ResultSet resultado)
            throws SQLException {

        Timestamp dataPaciente =
                resultado.getTimestamp("paciente_criado_em");

        Timestamp dataMedico =
                resultado.getTimestamp("medico_criado_em");

        Paciente paciente = new Paciente(
                resultado.getInt("paciente_id"),
                resultado.getString("paciente_nome"),
                resultado.getString("paciente_email"),
                resultado.getString("paciente_senha"),
                dataPaciente != null ? dataPaciente.toLocalDateTime() : null,
                resultado.getString("paciente_cpf"),
                resultado.getString("paciente_telefone")
        );

        Medico medico = new Medico(
                resultado.getInt("medico_id"),
                resultado.getString("medico_nome"),
                resultado.getString("medico_email"),
                resultado.getString("medico_senha"),
                dataMedico != null ? dataMedico.toLocalDateTime() : null,
                resultado.getString("medico_crm"),
                resultado.getString("medico_especialidade")
        );

        return new Consulta(
                resultado.getInt("consulta_id"),
                paciente,
                medico,
                resultado.getTimestamp("data_hora").toLocalDateTime(),
                StatusConsulta.fromBanco(resultado.getString("status")),
                resultado.getString("observacoes")
        );
    }

    @FunctionalInterface
    private interface Preparador {
        void preparar(PreparedStatement stmt) throws SQLException;
    }
}
