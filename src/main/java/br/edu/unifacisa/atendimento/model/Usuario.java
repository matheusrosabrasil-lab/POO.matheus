package br.edu.unifacisa.atendimento.model;

import java.time.LocalDateTime;

public abstract class Usuario {
    private int id;
    private String nome;
    private String email;
    private String senha;
    private LocalDateTime criadoEm;

    protected Usuario(int id, String nome, String email, String senha, LocalDateTime criadoEm) {
        this.id = id;
        setNome(nome);
        setEmail(email);
        setSenha(senha);
        this.criadoEm = criadoEm;
    }

    public abstract Perfil getPerfil();

    public int getId() { return id; }
    public void setId(int id) {
        if (id < 0) throw new IllegalArgumentException("ID não pode ser negativo.");
        this.id = id;
    }

    public String getNome() { return nome; }
    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) throw new IllegalArgumentException("Nome é obrigatório.");
        if (nome.trim().length() > 120) throw new IllegalArgumentException("Nome deve ter até 120 caracteres.");
        this.nome = nome.trim();
    }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        if (email == null || !email.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new IllegalArgumentException("Informe um e-mail válido.");
        this.email = email.trim().toLowerCase();
    }

    public String getSenha() { return senha; }
    public void setSenha(String senha) {
        if (senha == null || senha.length() < 6) throw new IllegalArgumentException("A senha deve ter no mínimo 6 caracteres.");
        this.senha = senha;
    }

    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }

    @Override
    public String toString() {
        return "Usuario{id=" + id + ", nome='" + nome + "', email='" + email + "', perfil=" + getPerfil() + "}";
    }
}
