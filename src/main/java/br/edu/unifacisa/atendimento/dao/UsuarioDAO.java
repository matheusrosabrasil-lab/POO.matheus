
package br.edu.unifacisa.atendimento.dao;

import br.edu.unifacisa.atendimento.db.ConexaoBD;
import br.edu.unifacisa.atendimento.exception.PersistenciaException;
import br.edu.unifacisa.atendimento.model.*;

import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UsuarioDAO implements Dao<Usuario> {

    @Override
    public Usuario inserir(Usuario usuario) {
        String sql = """
            INSERT INTO usuarios
            (nome, email, senha, perfil, crm, especialidade, cpf, telefone)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        String senhaHash = BCrypt.hashpw(usuario.getSenha(), BCrypt.gensalt(10));

        try (Connection conexao = ConexaoBD.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            preencherParametros(stmt, usuario, senhaHash);
            stmt.executeUpdate();

            try (ResultSet resultado = stmt.getGeneratedKeys()) {
                if (resultado.next()) {
                    usuario.setId(resultado.getInt(1));
                }
            }

            usuario.setSenha(senhaHash);
            return usuario;

        } catch (SQLException | IOException e) {
            throw new PersistenciaException(
                    "Não foi possível cadastrar o usuário.", e);
        }
    }

    @Override
    public void atualizar(Usuario usuario) {
        String sql = """
            UPDATE usuarios
            SET nome = ?, email = ?, senha = ?, perfil = ?,
                crm = ?, especialidade = ?, cpf = ?, telefone = ?
            WHERE id = ?
            """;

        String senhaHash = protegerSenha(usuario.getSenha());

        try (Connection conexao = ConexaoBD.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            preencherParametros(stmt, usuario, senhaHash);
            stmt.setInt(9, usuario.getId());

            if (stmt.executeUpdate() == 0) {
                throw new PersistenciaException(
                        "Usuário não encontrado para atualização.",
                        new SQLException("Nenhum registro atualizado."));
            }

            usuario.setSenha(senhaHash);

        } catch (SQLException | IOException e) {
            throw new PersistenciaException(
                    "Não foi possível atualizar o usuário.", e);
        }
    }

    @Override
    public void excluir(int id) {
        String sql = "DELETE FROM usuarios WHERE id = ?";

        try (Connection conexao = ConexaoBD.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, id);

            if (stmt.executeUpdate() == 0) {
                throw new PersistenciaException(
                        "Usuário não encontrado para exclusão.",
                        new SQLException("Nenhum registro excluído."));
            }

        } catch (SQLException | IOException e) {
            throw new PersistenciaException(
                    "Não foi possível excluir o usuário.", e);
        }
    }

    @Override
    public Optional<Usuario> buscarPorId(int id) {
        String sql = "SELECT * FROM usuarios WHERE id = ?";

        try (Connection conexao = ConexaoBD.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet resultado = stmt.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapearUsuario(resultado));
                }
            }

            return Optional.empty();

        } catch (SQLException | IOException e) {
            throw new PersistenciaException(
                    "Não foi possível buscar o usuário.", e);
        }
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        String sql = "SELECT * FROM usuarios WHERE email = ?";

        try (Connection conexao = ConexaoBD.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, email.trim().toLowerCase());

            try (ResultSet resultado = stmt.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapearUsuario(resultado));
                }
            }

            return Optional.empty();

        } catch (SQLException | IOException e) {
            throw new PersistenciaException(
                    "Não foi possível buscar o usuário pelo e-mail.", e);
        }
    }

    @Override
    public List<Usuario> listarTodos() {
        String sql = "SELECT * FROM usuarios ORDER BY id";

        List<Usuario> usuarios = new ArrayList<>();

        try (Connection conexao = ConexaoBD.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet resultado = stmt.executeQuery()) {

            while (resultado.next()) {
                usuarios.add(mapearUsuario(resultado));
            }

            return usuarios;

        } catch (SQLException | IOException e) {
            throw new PersistenciaException(
                    "Não foi possível listar os usuários.", e);
        }
    }

    private void preencherParametros(
            PreparedStatement stmt, Usuario usuario, String senha)
            throws SQLException {

        stmt.setString(1, usuario.getNome());
        stmt.setString(2, usuario.getEmail());
        stmt.setString(3, senha);
        stmt.setString(4, usuario.getPerfil().getValorBanco());

        if (usuario instanceof Medico medico) {
            stmt.setString(5, medico.getCrm());
            stmt.setString(6, medico.getEspecialidade());
        } else {
            stmt.setNull(5, Types.VARCHAR);
            stmt.setNull(6, Types.VARCHAR);
        }

        if (usuario instanceof Paciente paciente) {
            stmt.setString(7, paciente.getCpf());
            stmt.setString(8, paciente.getTelefone());
        } else {
            stmt.setNull(7, Types.VARCHAR);
            stmt.setNull(8, Types.VARCHAR);
        }
    }

    private Usuario mapearUsuario(ResultSet resultado) throws SQLException {
        int id = resultado.getInt("id");
        String nome = resultado.getString("nome");
        String email = resultado.getString("email");
        String senha = resultado.getString("senha");

        Timestamp timestamp = resultado.getTimestamp("criado_em");

        java.time.LocalDateTime criadoEm =
                timestamp != null ? timestamp.toLocalDateTime() : null;

        Perfil perfil = Perfil.fromBanco(resultado.getString("perfil"));

        switch (perfil) {
            case MEDICO:
                return new Medico(
                        id, nome, email, senha, criadoEm,
                        resultado.getString("crm"),
                        resultado.getString("especialidade")
                );

            case PACIENTE:
                return new Paciente(
                        id, nome, email, senha, criadoEm,
                        resultado.getString("cpf"),
                        resultado.getString("telefone")
                );

            case SECRETARIA:
                return new Secretaria(
                        id, nome, email, senha, criadoEm
                );

            default:
                throw new SQLException("Perfil de usuário inválido.");
        }
    }

    private String protegerSenha(String senha) {
        if (senha.startsWith("$2a$")
                || senha.startsWith("$2b$")
                || senha.startsWith("$2y$")) {
            return senha;
        }

        return BCrypt.hashpw(senha, BCrypt.gensalt(10));
    }
}
