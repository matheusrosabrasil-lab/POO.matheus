
package br.edu.unifacisa.atendimento.service;

import br.edu.unifacisa.atendimento.dao.ConsultaDAO;
import br.edu.unifacisa.atendimento.exception.RegraNegocioException;
import br.edu.unifacisa.atendimento.model.*;

import java.time.LocalDateTime;
import java.util.List;

public class ConsultaService {

    private final ConsultaDAO consultaDAO;

    public ConsultaService() {
        this.consultaDAO = new ConsultaDAO();
    }

    // Construtor para permitir testes com DAO controlado
    public ConsultaService(ConsultaDAO consultaDAO) {
        this.consultaDAO = consultaDAO;
    }

    // RN02, RN03 e RN04: agendamento
    public Consulta agendar(
            Paciente paciente,
            Medico medico,
            LocalDateTime dataHora) {

        if (paciente == null) {
            throw new RegraNegocioException("Paciente é obrigatório.");
        }

        if (medico == null) {
            throw new RegraNegocioException("Médico é obrigatório.");
        }

        if (dataHora == null) {
            throw new RegraNegocioException("Data e hora são obrigatórias.");
        }

        if (!dataHora.isAfter(LocalDateTime.now())) {
            throw new RegraNegocioException(
                    "A consulta deve ser agendada para uma data futura.");
        }

        List<Consulta> consultas =
                consultaDAO.listarPorMedico(medico.getId());

        for (Consulta existente : consultas) {
            if (existente.getDataHora().equals(dataHora)
                    && existente.getStatus() == StatusConsulta.AGENDADA) {
                throw new RegraNegocioException(
                        "Este médico já possui uma consulta nesse horário.");
            }
        }

        Consulta consulta = new Consulta(
                0,
                paciente,
                medico,
                dataHora,
                StatusConsulta.AGENDADA,
                null
        );

        return consultaDAO.inserir(consulta);
    }

    // RN05: cancelar somente consulta agendada
    public void cancelar(int consultaId) {

        Consulta consulta = buscarConsulta(consultaId);

        if (consulta.getStatus() != StatusConsulta.AGENDADA) {
            throw new RegraNegocioException(
                    "Somente consultas agendadas podem ser canceladas.");
        }

        consulta.setStatus(StatusConsulta.CANCELADA);
        consultaDAO.atualizar(consulta);
    }

    // RN06: somente o médico responsável pode registrar atendimento
    public void registrarAtendimento(
            int consultaId,
            int medicoId,
            String observacoes) {

        Consulta consulta = buscarConsulta(consultaId);

        if (consulta.getMedico().getId() != medicoId) {
            throw new RegraNegocioException(
                    "Somente o médico responsável pode registrar o atendimento.");
        }

        if (consulta.getStatus() != StatusConsulta.AGENDADA) {
            throw new RegraNegocioException(
                    "Somente consultas agendadas podem ser realizadas.");
        }

        if (observacoes == null || observacoes.trim().isEmpty()) {
            throw new RegraNegocioException(
                    "As observações do atendimento são obrigatórias.");
        }

        consulta.setObservacoes(observacoes.trim());
        consulta.setStatus(StatusConsulta.REALIZADA);

        consultaDAO.atualizar(consulta);
    }

    private Consulta buscarConsulta(int id) {

        if (id <= 0) {
            throw new RegraNegocioException(
                    "Informe um ID de consulta válido.");
        }

        return consultaDAO.buscarPorId(id)
                .orElseThrow(() -> new RegraNegocioException(
                        "Consulta não encontrada."));
    }
}
