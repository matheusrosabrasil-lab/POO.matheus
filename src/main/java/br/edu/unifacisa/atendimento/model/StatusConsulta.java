package br.edu.unifacisa.atendimento.model;

public enum StatusConsulta {
    AGENDADA("agendada"),
    REALIZADA("realizada"),
    CANCELADA("cancelada");

    private final String valorBanco;

    StatusConsulta(String valorBanco) { this.valorBanco = valorBanco; }

    public String getValorBanco() { return valorBanco; }

    public static StatusConsulta fromBanco(String valor) {
        for (StatusConsulta status : values()) {
            if (status.valorBanco.equalsIgnoreCase(valor)) return status;
        }
        throw new IllegalArgumentException("Status de consulta inválido: " + valor);
    }
}
