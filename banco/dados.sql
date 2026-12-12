USE atendimento_medico;

-- Dados fictícios para a primeira entrega. As senhas podem estar em texto nesta etapa.
INSERT INTO usuarios (id, nome, email, senha, perfil, crm, especialidade) VALUES
(1, 'Dr. Carlos Souza', 'carlos.medico@teste.com', '123456', 'medico', 'CRM12345', 'Clínica Geral'),
(2, 'Dra. Mariana Alves', 'mariana.medica@teste.com', '123456', 'medico', 'CRM67890', 'Pediatria');

INSERT INTO usuarios (id, nome, email, senha, perfil) VALUES
(3, 'Ana Lima', 'ana.secretaria@teste.com', '123456', 'secretaria');

INSERT INTO usuarios (id, nome, email, senha, perfil, cpf, telefone) VALUES
(4, 'João Silva', 'joao.paciente@teste.com', '123456', 'paciente', '12345678901', '83999990001'),
(5, 'Maria Oliveira', 'maria.paciente@teste.com', '123456', 'paciente', '12345678902', '83999990002'),
(6, 'Pedro Santos', 'pedro.paciente@teste.com', '123456', 'paciente', '12345678903', '83999990003');

INSERT INTO consultas (paciente_id, medico_id, data_hora, status, observacoes) VALUES
(4, 1, '2026-11-12 09:00:00', 'agendada', NULL),
(5, 2, '2026-11-12 10:00:00', 'agendada', NULL),
(6, 1, '2026-11-13 14:00:00', 'agendada', NULL),
(4, 2, '2026-11-14 15:30:00', 'realizada', 'Consulta de demonstração.');
