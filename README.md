# Banco de Dados do Atendimento Médico com POO — 1ª entrega

**Aluno:** Matheus Brasil Rosa Oliveira  
**Matrícula:** 2515050118  
**Disciplina:** Programação Orientada a Objetos — 2026.2

Projeto Java 17 + Maven + MySQL 8, seguindo os requisitos da primeira entrega do enunciado.

## O que está implementado
- `schema.sql` com as tabelas `usuarios` e `consultas` e os ENUMs exigidos.
- `dados.sql` com 1 secretária, 2 médicos, 3 pacientes e 4 consultas fictícias.
- Diagrama UML em `docs/diagrama-classes.png`.
- Classes `Usuario` (abstrata), `Medico`, `Secretaria`, `Paciente` e `Consulta`.
- Enums `Perfil` e `StatusConsulta`, com conversão para os valores do banco.
- Encapsulamento e validações nos setters.
- `ConexaoBD` lendo `db.properties`.
- `Main` usa JDBC e `PreparedStatement` para ler usuários e consultas, criar objetos e imprimi-los.
- Demonstração de herança e polimorfismo por `getPerfil()`.

## 1. Pré-requisitos
- Java 17 ou superior.
- Maven.
- MySQL 8 e MySQL Workbench ou DBeaver.

Confira:
```bash
java -version
mvn -version
```

## 2. Criar banco e inserir dados
No MySQL Workbench, execute primeiro `banco/schema.sql` e depois `banco/dados.sql`.
Ou pelo terminal:
```bash
mysql -u root -p < banco/schema.sql
mysql -u root -p atendimento_medico < banco/dados.sql
```
O banco `atendimento_medico` é compartilhado com o projeto REST. Não altere nomes de tabelas ou colunas.

## 3. Configurar JDBC
Copie `src/main/resources/db.properties.example` para `src/main/resources/db.properties` e ajuste a senha do MySQL:
```properties
db.url=jdbc:mysql://localhost:3306/atendimento_medico?useSSL=false&serverTimezone=America/Sao_Paulo&allowPublicKeyRetrieval=true
db.usuario=root
db.senha=sua-senha
```
O arquivo real `db.properties` está no `.gitignore`; não o envie ao GitHub.

## 4. Executar
Na pasta principal do projeto:
```bash
mvn compile exec:java
```
A saída deve mostrar a conexão bem-sucedida, os usuários, as consultas, o perfil de cada subclasse e a validação da senha curta.

Se a senha do banco estiver errada, a aplicação deve exibir uma mensagem de falha de conexão.

## 5. Estrutura
```text
poo-atendimento/
├── banco/
│   ├── schema.sql
│   └── dados.sql
├── docs/
│   └── diagrama-classes.png
├── src/main/resources/
│   └── db.properties.example
├── src/main/java/br/edu/unifacisa/atendimento/
│   ├── model/
│   │   ├── Usuario.java
│   │   ├── Medico.java
│   │   ├── Secretaria.java
│   │   ├── Paciente.java
│   │   ├── Consulta.java
│   │   ├── Perfil.java
│   │   └── StatusConsulta.java
│   ├── db/ConexaoBD.java
│   └── Main.java
├── .gitignore
└── pom.xml
```

## 6. Escopo desta entrega
O enunciado reserva para a segunda entrega os DAOs com CRUD, regras de negócio completas, BCrypt, menu de console e testes JUnit. Esses itens não foram incluídos nesta versão para manter o escopo da primeira entrega.

## Antes de enviar
1. Configure `db.properties` com a sua senha real.
2. Execute os dois scripts SQL no MySQL.
3. Rode `mvn compile exec:java` e confira a saída.
4. Faça prints reais do Workbench, do diagrama, do código e da execução.
5. Suba o projeto no GitHub e grave o vídeo demonstrando os itens da seção 4.2.
6. Preencha a capa do documento do professor com os links reais do repositório e vídeo.
