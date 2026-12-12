package br.edu.unifacisa.atendimento.model;

import java.time.LocalDateTime;

public class Paciente extends Usuario {
    private String cpf;
    private String telefone;

    public Paciente(int id, String nome, String email, String senha, LocalDateTime criadoEm,
                    String cpf, String telefone) {
        super(id, nome, email, senha, criadoEm);
        setCpf(cpf);
        setTelefone(telefone);
    }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) {
        if (cpf == null || !cpf.trim().matches("\\d{11}")) throw new IllegalArgumentException("CPF deve conter 11 números.");
        this.cpf = cpf.trim();
    }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) {
        if (telefone != null && telefone.length() > 20) throw new IllegalArgumentException("Telefone deve ter até 20 caracteres.");
        this.telefone = telefone;
    }

    @Override public Perfil getPerfil() { return Perfil.PACIENTE; }

    @Override public String toString() {
        return "Paciente{id=" + getId() + ", nome='" + getNome() + "', email='" + getEmail()
                + "', cpf='" + cpf + "', telefone='" + telefone + "'}";
    }
}
