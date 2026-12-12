
package br.edu.unifacisa.atendimento;

import br.edu.unifacisa.atendimento.dao.UsuarioDAO;
import br.edu.unifacisa.atendimento.dao.ConsultaDAO;
import br.edu.unifacisa.atendimento.model.*;
import br.edu.unifacisa.atendimento.service.ConsultaService;
import br.edu.unifacisa.atendimento.exception.RegraNegocioException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    private static final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private static final ConsultaDAO consultaDAO = new ConsultaDAO();
    private static final ConsultaService consultaService = new ConsultaService(consultaDAO);

    public static void main(String[] args) {

        int opcao;

        System.out.println("==================================");
        System.out.println(" SISTEMA DE ATENDIMENTO MÉDICO");
        System.out.println("==================================");

        do {
            exibirMenu();
            opcao = lerInteiro("Escolha uma opção: ");

            try {
                switch (opcao) {
                    case 1 -> cadastrarUsuario();
                    case 2 -> listarUsuarios();
                    case 3 -> agendarConsulta();
                    case 4 -> listarConsultas();
                    case 5 -> buscarConsultasPorMedico();
                    case 6 -> buscarConsultasPorPaciente();
                    case 7 -> buscarConsultasPorData();
                    case 8 -> registrarAtendimento();
                    case 9 -> cancelarConsulta();
                    case 0 -> System.out.println("Sistema encerrado.");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (RegraNegocioException e) {
                System.out.println("Regra de negócio: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
            }

            System.out.println();

        } while (opcao != 0);

        scanner.close();
    }

    private static void exibirMenu() {
        System.out.println("\n========== MENU PRINCIPAL ==========");
        System.out.println("1 - Cadastrar usuário");
        System.out.println("2 - Listar usuários");
        System.out.println("3 - Agendar consulta");
        System.out.println("4 - Listar todas as consultas");
        System.out.println("5 - Consultas por médico");
        System.out.println("6 - Consultas por paciente");
        System.out.println("7 - Consultas por data");
        System.out.println("8 - Registrar atendimento");
        System.out.println("9 - Cancelar consulta");
        System.out.println("0 - Sair");
        System.out.println("====================================");
    }

    private static void cadastrarUsuario() {

        System.out.println("\n===== CADASTRO DE USUÁRIO =====");

        System.out.println("1 - Médico");
        System.out.println("2 - Paciente");
        System.out.println("3 - Secretária");

        int perfil = lerInteiro("Escolha o perfil: ");

        if (perfil < 1 || perfil > 3) {
            System.out.println("Perfil inválido.");
            return;
        }

        System.out.print("Nome: ");
        String nome = scanner.nextLine();

        System.out.print("E-mail: ");
        String email = scanner.nextLine();

        System.out.print("Senha: ");
        String senha = scanner.nextLine();

        Usuario usuario;

        switch (perfil) {
            case 1 -> {
                System.out.print("CRM: ");
                String crm = scanner.nextLine();

                System.out.print("Especialidade: ");
                String especialidade = scanner.nextLine();

                usuario = new Medico(
                        0, nome, email, senha, null, crm, especialidade
                );
            }

            case 2 -> {
                System.out.print("CPF (11 números): ");
                String cpf = scanner.nextLine();

                System.out.print("Telefone: ");
                String telefone = scanner.nextLine();

                usuario = new Paciente(
                        0, nome, email, senha, null, cpf, telefone
                );
            }

            default -> usuario = new Secretaria(
                    0, nome, email, senha, null
            );
        }

        usuarioDAO.inserir(usuario);

        System.out.println("Usuário cadastrado com sucesso!");
        System.out.println("ID: " + usuario.getId());
    }

    private static void listarUsuarios() {

        System.out.println("\n===== USUÁRIOS CADASTRADOS =====");

        List<Usuario> usuarios = usuarioDAO.listarTodos();

        if (usuarios.isEmpty()) {
            System.out.println("Nenhum usuário cadastrado.");
            return;
        }

        for (Usuario usuario : usuarios) {
            System.out.println(usuario);
        }
    }

    private static void agendarConsulta() {

        System.out.println("\n===== AGENDAR CONSULTA =====");

        listarUsuarios();

        int pacienteId = lerInteiro("ID do paciente: ");
        int medicoId = lerInteiro("ID do médico: ");

        Usuario usuarioPaciente = usuarioDAO.buscarPorId(pacienteId)
                .orElseThrow(() ->
                        new RegraNegocioException("Paciente não encontrado."));

        Usuario usuarioMedico = usuarioDAO.buscarPorId(medicoId)
                .orElseThrow(() ->
                        new RegraNegocioException("Médico não encontrado."));

        if (!(usuarioPaciente instanceof Paciente)) {
            throw new RegraNegocioException("O ID informado não pertence a um paciente.");
        }

        if (!(usuarioMedico instanceof Medico)) {
            throw new RegraNegocioException("O ID informado não pertence a um médico.");
        }

        System.out.println("Informe a data e hora no formato: 2026-12-15T14:30");
        System.out.print("Data e hora: ");

        LocalDateTime dataHora;

        try {
            dataHora = LocalDateTime.parse(scanner.nextLine());
        } catch (DateTimeParseException e) {
            throw new RegraNegocioException("Formato inválido. Use AAAA-MM-DDTHH:MM.");
        }

        Consulta consulta = consultaService.agendar(
                (Paciente) usuarioPaciente,
                (Medico) usuarioMedico,
                dataHora
        );

        System.out.println("Consulta agendada com sucesso!");
        System.out.println("ID da consulta: " + consulta.getId());
    }

    private static void listarConsultas() {

        System.out.println("\n===== TODAS AS CONSULTAS =====");

        List<Consulta> consultas = consultaDAO.listarTodos();

        exibirConsultas(consultas);
    }

    private static void buscarConsultasPorMedico() {

        System.out.println("\n===== CONSULTAS POR MÉDICO =====");

        int medicoId = lerInteiro("ID do médico: ");

        Usuario usuario = usuarioDAO.buscarPorId(medicoId)
                .orElseThrow(() ->
                        new RegraNegocioException("Médico não encontrado."));

        if (!(usuario instanceof Medico)) {
            throw new RegraNegocioException("O ID informado não pertence a um médico.");
        }

        List<Consulta> consultas = consultaDAO.listarPorMedico(medicoId);

        exibirConsultas(consultas);
    }

    private static void buscarConsultasPorPaciente() {

        System.out.println("\n===== CONSULTAS POR PACIENTE =====");

        int pacienteId = lerInteiro("ID do paciente: ");

        Usuario usuario = usuarioDAO.buscarPorId(pacienteId)
                .orElseThrow(() ->
                        new RegraNegocioException("Paciente não encontrado."));

        if (!(usuario instanceof Paciente)) {
            throw new RegraNegocioException("O ID informado não pertence a um paciente.");
        }

        List<Consulta> consultas = consultaDAO.listarPorPaciente(pacienteId);

        exibirConsultas(consultas);
    }

    private static void buscarConsultasPorData() {

        System.out.println("\n===== CONSULTAS POR DATA =====");

        System.out.print("Data (AAAA-MM-DD): ");

        try {
            LocalDate data = LocalDate.parse(scanner.nextLine());

            List<Consulta> consultas = consultaDAO.listarPorData(data);

            exibirConsultas(consultas);

        } catch (DateTimeParseException e) {
            throw new RegraNegocioException("Data inválida. Use AAAA-MM-DD.");
        }
    }

    private static void registrarAtendimento() {

        System.out.println("\n===== REGISTRAR ATENDIMENTO =====");

        int consultaId = lerInteiro("ID da consulta: ");
        int medicoId = lerInteiro("ID do médico responsável: ");

        System.out.print("Observações do atendimento: ");
        String observacoes = scanner.nextLine();

        consultaService.registrarAtendimento(
                consultaId, medicoId, observacoes
        );

        System.out.println("Atendimento registrado com sucesso!");
    }

    private static void cancelarConsulta() {

        System.out.println("\n===== CANCELAR CONSULTA =====");

        int consultaId = lerInteiro("ID da consulta: ");

        consultaService.cancelar(consultaId);

        System.out.println("Consulta cancelada com sucesso!");
    }

    private static void exibirConsultas(List<Consulta> consultas) {

        if (consultas.isEmpty()) {
            System.out.println("Nenhuma consulta encontrada.");
            return;
        }

        for (Consulta consulta : consultas) {
            System.out.println(consulta);
        }
    }

    private static int lerInteiro(String mensagem) {

        while (true) {
            System.out.print(mensagem);

            try {
                int valor = Integer.parseInt(scanner.nextLine());
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido.");
            }
        }
    }
}
