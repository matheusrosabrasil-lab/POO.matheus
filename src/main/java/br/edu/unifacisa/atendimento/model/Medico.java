package br.edu.unifacisa.atendimento.model;

import java.time.LocalDateTime;

public class Medico extends Usuario {
    private String crm;
    private String especialidade;

    public Medico(int id, String nome, String email, String senha, LocalDateTime criadoEm,
                  String crm, String especialidade) {
        super(id, nome, email, senha, criadoEm);
        setCrm(crm);
        setEspecialidade(especialidade);
    }

    public String getCrm() { return crm; }
    public void setCrm(String crm) {
        if (crm == null || crm.trim().isEmpty()) throw new IllegalArgumentException("CRM é obrigatório para médico.");
        if (crm.trim().length() > 20) throw new IllegalArgumentException("CRM deve ter até 20 caracteres.");
        this.crm = crm.trim();
    }

    public String getEspecialidade() { return especialidade; }
    public void setEspecialidade(String especialidade) {
        if (especialidade == null || especialidade.trim().isEmpty()) throw new IllegalArgumentException("Especialidade é obrigatória.");
        if (especialidade.trim().length() > 80) throw new IllegalArgumentException("Especialidade deve ter até 80 caracteres.");
        this.especialidade = especialidade.trim();
    }

    @Override public Perfil getPerfil() { return Perfil.MEDICO; }

    @Override public String toString() {
        return "Medico{id=" + getId() + ", nome='" + getNome() + "', email='" + getEmail()
                + "', crm='" + crm + "', especialidade='" + especialidade + "'}";
    }
}
