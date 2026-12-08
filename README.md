# Sistema Hospitalar — Sprint 2

**Pontifícia Universidade Católica de Minas Gerais**  
**Curso:** Engenharia de Software  
**Disciplina:** Programação Modular  
**Aluno:** Daniel Heber de Souza Godinho

Implementação da Sprint 2 do trabalho prático **Sistema Hospitalar**, dando continuidade à modelagem e ao protótipo de telas da Sprint 1.

## O que foi implementado

- API REST em **Java 17+ + Spring Boot 3.5**, estruturada em camadas (Controller, Service, Repository e Model/Domínio).
- Persistência em **PostgreSQL**, com **H2 somente para os testes automatizados**.
- Gerenciamento de pacientes, profissionais e quartos; agendamento e acompanhamento de consultas; internações e altas.
- Herança e polimorfismo para clínico geral, médico especialista, cirurgião, consulta de rotina, consulta especializada, emergência e procedimento cirúrgico; encaminhamento feito por clínico geral para especialidade.
- Regras de estados da consulta; compatibilidade de especialidade; prioridades de emergência; estados de cirurgia; disponibilidade de horários e de vagas em quartos.
- Histórico médico derivado das consultas concluídas e internações do paciente.
- Validações, respostas HTTP de erro coerentes e testes automatizados.

## Estrutura do repositório

```text
.
├── src/main/java/br/com/danielgodinho/hospitalar/
│   ├── api/                # Controllers, DTOs, respostas e tratamento de erros
│   ├── dominio/            # Entidades, herança, enums e regras do domínio
│   ├── repositorio/        # Acesso aos dados (Spring Data JPA)
│   ├── servico/            # Orquestração das operações e transações
│   └── SistemaHospitalarApplication.java
├── src/main/resources/application.yml
├── src/test/             # Testes de integração com H2
├── docs/
│   ├── Diagrama_de_Classes_Sprint_2.pdf
│   ├── diagrama-classes-sprint2.dot
│   ├── decisoes-tecnicas.md
│   ├── exemplos-api.http
│   └── roteiro-apresentacao.md
├── front-end/            # Protótipo original da Sprint 1 (HTML e CSS)
├── Cartões CRC - Sistema Hospitalar.docx  # Entrega original da Sprint 1
├── Diagrama de Classes - Sistema Hospitalar.pdf  # Entrega original da Sprint 1
├── compose.yaml
├── pom.xml
└── README.md
```

## Pré-requisitos

- **Java JDK 17 ou superior** (`java -version`)
- **Maven 3.6.3+** (`mvn -version`) ou o Maven Wrapper incluído (`mvnw` / `mvnw.cmd`)
- **Docker Desktop com Docker Compose** para iniciar o PostgreSQL. Alternativamente, um PostgreSQL 16+ instalado localmente.

## Como executar

1. Abra um terminal na pasta principal do projeto (a que contém `pom.xml`).
2. Inicie o PostgreSQL:

   ```bash
   docker compose up -d
   ```

3. Execute a aplicação:

   **Windows (PowerShell):**

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

   **Linux/macOS:**

   ```bash
   ./mvnw spring-boot:run
   ```

   Se já tiver Maven instalado, pode usar `mvn spring-boot:run`.

4. Acesse [http://localhost:8080/](http://localhost:8080/). A raiz retorna uma mensagem JSON com as rotas disponíveis.
5. Use Postman, Insomnia ou `docs/exemplos-api.http` para cadastrar dados e testar as regras.

**Para encerrar o banco:** `docker compose down`. O volume `hospital_dados` preserva as informações entre execuções.

### Configuração alternativa do PostgreSQL

Se o banco já estiver instalado, crie um banco chamado `hospital` e configure as variáveis de ambiente:

| Variável | Valor padrão |
| --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/hospital` |
| `DB_USER` | `hospital` |
| `DB_PASSWORD` | `hospital` |
| `SERVER_PORT` | `8080` |

As credenciais do Compose são apenas para ambiente local de estudo. Não reutilize essas senhas em produção.

## Endpoints REST

As cinco rotas do enunciado estão implementadas. Rotas adicionais permitem testar emergências, cirurgias e histórico.

| Método | Rota | Finalidade |
| --- | --- | --- |
| GET / POST | `/pacientes` | Listar / cadastrar pacientes |
| GET / PUT / DELETE | `/pacientes/{id}` | Consultar / alterar / excluir paciente sem histórico |
| GET | `/pacientes/{id}/historico` | Consultar histórico médico |
| GET / POST | `/profissionais` | Listar / cadastrar profissionais |
| GET / PUT / DELETE | `/profissionais/{id}` | Consultar / alterar / excluir profissional sem histórico |
| GET | `/profissionais?especialidade=Cardiologia` | Consultar médicos pela área |
| GET / POST | `/encaminhamentos` | Listar / registrar encaminhamentos de clínicos gerais |
| GET / POST | `/quartos` | Listar / cadastrar quartos, com ocupação e vagas calculadas |
| GET / PUT / DELETE | `/quartos/{id}` | Consultar / alterar / excluir quarto sem histórico |
| GET / POST | `/consultas` | Listar / agendar consultas |
| GET | `/consultas/{id}` | Consultar uma consulta |
| PATCH | `/consultas/{id}/situacao` | Mudar situação conforme transições válidas |
| PATCH | `/consultas/{id}/observacoes` | Registrar observações após conclusão |
| GET / POST | `/internacoes` | Listar / admitir paciente |
| GET | `/internacoes/{id}` | Consultar uma internação |
| PATCH | `/internacoes/{id}/alta` | Registrar alta e liberar vaga |
| PATCH | `/internacoes/{id}/observacoes` | Atualizar observações da internação ativa |
| GET / POST | `/emergencias` | Listar / registrar emergências |
| GET | `/emergencias/{id}` | Consultar emergência |
| PATCH | `/emergencias/{id}/situacao` | Iniciar / concluir atendimento emergencial |
| GET / POST | `/cirurgias` | Listar / agendar cirurgias |
| GET | `/cirurgias/{id}` | Consultar cirurgia |
| PATCH | `/cirurgias/{id}/iniciar` | Registrar início e data/hora efetiva |
| PATCH | `/cirurgias/{id}/concluir` | Concluir cirurgia que já foi iniciada |
| PATCH | `/cirurgias/{id}/cancelar` | Cancelar cirurgia ainda agendada |

### Exemplo rápido de cadastro

`POST http://localhost:8080/pacientes` com `Content-Type: application/json`:

```json
{
  "nome": "Maria Souza",
  "cpf": "12345678901",
  "dataNascimento": "1998-04-15",
  "telefone": "31999990001",
  "endereco": "Rua A, 100",
  "email": "maria@example.com"
}
```

A resposta retorna `201 Created` com o `id` gerado. Esse UUID deve ser usado em novas consultas e internações. O arquivo `docs/exemplos-api.http` tem exemplos completos, em ordem.

### Categorias e situações válidas

**Profissionais:** `CLINICO_GERAL`, `ESPECIALISTA`, `CIRURGIAO`.

**Encaminhamentos:** devem informar `pacienteId`, `clinicoId`, `especialidadeDestino`, `justificativa` e `dataHora`. O profissional de origem precisa ser um clínico geral.

**Consultas:** tipo `ROTINA` ou `ESPECIALIZADA`. Estados: `AGENDADA`, `CONFIRMADA`, `EM_ATENDIMENTO`, `CONCLUIDA`, `CANCELADA`, `NAO_COMPARECEU`.

**Emergências:** prioridades `BAIXA`, `MODERADA`, `ALTA`, `CRITICA`. Estados: `AGUARDANDO_AVALIACAO`, `EM_ATENDIMENTO`, `CONCLUIDO`.

**Cirurgias:** `AGENDADO`, `EM_ANDAMENTO`, `CONCLUIDO`, `CANCELADO`.

**Quartos:** `INDIVIDUAL`, `COLETIVO`, `UTI`. A situação `DISPONIVEL` / `OCUPADO` é derivada das internações ativas. Um quarto ocupado ainda pode ter vagas se sua capacidade for maior que a ocupação.

## Testes automatizados

Rode sem precisar de PostgreSQL ou Docker:

**Windows:**

```powershell
.\mvnw.cmd test
```

**Linux/macOS:**

```bash
./mvnw test
```

O perfil de testes usa um banco H2 em memória. Os testes verificam HTTP 201/400/404/409, conflito de agenda, filtro de especialistas, encaminhamento, transições de consultas, cirurgia e emergência, lotação e liberação de vaga e histórico.

## Modelagem e decisões

- [Diagrama atualizado em PDF](docs/Diagrama_de_Classes_Sprint_2.pdf)
- [Arquivo-fonte do diagrama (Graphviz)](docs/diagrama-classes-sprint2.dot)
- [Requisitos e decisões técnicas](docs/decisoes-tecnicas.md)
- [Exemplos para testar a API](docs/exemplos-api.http)
- [Resultado dos testes automatizados](docs/resultado-testes.md)
- [Roteiro de apresentação](docs/roteiro-apresentacao.md)

O documento de decisões distingue os requisitos que vieram do professor de escolhas de implementação (por exemplo, os tipos específicos de quarto). O arquivo `.dot` permite regenerar o PDF com `dot -Tpdf docs/diagrama-classes-sprint2.dot -o docs/Diagrama_de_Classes_Sprint_2.pdf`.

## Continuidade da Sprint 1

O protótipo original continua em `front-end/index.html`. Ele representa as telas estáticas da Sprint 1 e **não está integrado à API REST**; a integração visual não consta das entregas explícitas do PDF da Sprint 2. Os cartões CRC e o diagrama anteriores também foram preservados.