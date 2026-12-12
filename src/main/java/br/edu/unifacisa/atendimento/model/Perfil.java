package br.edu.unifacisa.atendimento.model;

public enum Perfil {
    MEDICO("medico"),
    SECRETARIA("secretaria"),
    PACIENTE("paciente");

    private final String valorBanco;

    Perfil(String valorBanco) { this.valorBanco = valorBanco; }

    public String getValorBanco() { return valorBanco; }

    public static Perfil fromBanco(String valor) {
        for (Perfil perfil : values()) {
            if (perfil.valorBanco.equalsIgnoreCase(valor)) return perfil;
        }
        throw new IllegalArgumentException("Perfil inválido: " + valor);
    }
}
