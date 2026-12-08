# Requisitos, regras e decisões técnicas

**Aluno:** Daniel Heber de Souza Godinho  
**Disciplina:** Programação Modular — PUC Minas  
**Trabalho:** Sistema Hospitalar, Sprint 2

## Fontes e continuidade

- `PM_TRABALHOPRATICO-3.pdf`: enunciado geral do sistema, fornecido no planejamento da atividade.
- `SPRINT2_TPPM-2.pdf`: requisitos próprios da Sprint 2, de 3 páginas.
- `Diagrama de Classes - Sistema Hospitalar.pdf`: modelagem realizada na Sprint 1.
- `Cartões CRC - Sistema Hospitalar.docx`: responsabilidades e colaboradores definidos na Sprint 1.
- `front-end/`: protótipos estáticos da Sprint 1, mantidos sem alteração.

## Matriz de atendimento da Sprint 2

| Requisito explícito | Local da implementação |
| --- | --- |
| Diagrama de classes atualizado | `docs/Diagrama_de_Classes_Sprint_2.pdf` e `.dot` |
| Classes de domínio, atributos, comportamentos e regras | `src/main/java/.../dominio/` |
| API REST Spring Boot | `src/main/java/.../api/` |
| `/pacientes` | `PacienteController`, `CadastroService` |
| `/profissionais` | `ProfissionalController`, `CadastroService` |
| `/consultas` | `ConsultaController`, `AgendaService` |
| `/internacoes` | `InternacaoController`, `InternacaoService` |
| `/quartos` | `QuartoController`, `CadastroService` |
| Clínico geral, especialista, cirurgião | Herança de `ProfissionalSaude` com suas três subclasses |
| Encaminhamento por clínico geral | `ClinicoGeral.encaminhar` e `EncaminhamentoController` |
| Rotina, especializada, emergência, cirurgia | Herança de `Atendimento` e validação polimórfica |
| Enum de situações de consulta | `SituacaoConsulta`, máquina de estados em `Consulta` |
| Prioridade de emergência predefinida | `PrioridadeEmergencia` |
| Cirurgia com estados e dados previstos/efetivos | `ProcedimentoCirurgico`, `SituacaoCirurgia` |
| Tipos de quarto | `TipoQuarto`, validação em `Quarto` |

## Regras herdadas do projeto original

1. Pacientes podem ter muitas consultas e internações; o histórico é obtido a partir desses registros.
2. Cada consulta tem um paciente e um profissional responsável.
3. Consultas agendadas/confirmadas/em atendimento e cirurgias agendadas/em andamento disputam o mesmo horário de um profissional. Um horário ocupado impede outro agendamento.
4. Internação depende de paciente, profissional e quarto válidos com vagas. A admissão bloqueia o registro de quarto no banco durante a verificação de lotação.
5. A ocupação conta apenas internações que ainda não têm alta efetiva; uma previsão de alta não libera a vaga.
6. Não é permitido reduzir a capacidade abaixo da ocupação nem registrar alta anterior à entrada.
7. O histórico apresenta consultas concluídas e todas as internações do paciente.

## Regras novas da Sprint 2

- Consulta de rotina: precisa de `ClinicoGeral`.
- Clínico geral: pode registrar encaminhamento do paciente para uma especialidade, com data e justificativa.
- Consulta especializada: precisa de `MedicoEspecialista` com especialidade igual à solicitada (comparação sem distinção de maiúsculas/minúsculas).
- Emergência: classificação `BAIXA`, `MODERADA`, `ALTA`, `CRITICA`; situação vai de `AGUARDANDO_AVALIACAO` para `EM_ATENDIMENTO` e então `CONCLUIDO`.
- Cirurgia: só aceita `Cirurgiao`; mantém descrição, tipo, observações pré e pós, datas previstas e efetivas; só conclui após iniciar.
- Consulta: situações `AGENDADA`, `CONFIRMADA`, `EM_ATENDIMENTO`, `CONCLUIDA`, `CANCELADA`, `NAO_COMPARECEU`. Estados finais não retornam a agendada. O histórico guarda apenas consultas concluídas.
- Dados são persistidos em PostgreSQL, com controladores REST, serviços, repositórios e tratamento de erros.

## Escolhas técnicas (não especificadas literalmente no enunciado)

Estas escolhas tornam o sistema executável e demonstrável, mas **não devem ser apresentadas como exigências textuais do professor**:

- **Quartos:** adotamos os tipos `INDIVIDUAL`, `COLETIVO` e `UTI`. Individual e UTI possuem uma vaga; coletivo tem no mínimo duas. O documento da Sprint 2 pede tipos, mas não os nomeia.
- **Persistência:** PostgreSQL 16, relacional, escolhido por integridade referencial, transações e suporte a bloqueio pessimista durante a admissão. H2 é usado somente nos testes automatizados.
- **Modelagem de atendimento:** herança JPA `SINGLE_TABLE` para evitar duplicação de dados comuns entre modalidades. A classe abstrata `Consulta` complementa `Atendimento`.
- **Status e cancelamentos:** transições são restritas. A consulta pode ir de agendada a confirmada, em atendimento, cancelada ou não compareceu. De confirmada pode iniciar, cancelar ou registrar ausência. De em atendimento pode concluir. Concluída/cancelada/ausente são terminais. Cirurgia agendada pode iniciar ou cancelar; em andamento pode concluir.
- **Fluxo de internação:** impedimos duas internações simultaneamente ativas para o mesmo paciente.
- **Exclusão:** cadastro de paciente, profissional ou quarto com histórico relacionado não é apagado, preservando integridade. Atendimentos não são removidos fisicamente pela API.
- **Rotas adicionais:** `/emergencias`, `/cirurgias`, `/encaminhamentos` e `/pacientes/{id}/historico` complementam as cinco rotas obrigatórias, pois são necessárias para exercitar todas as regras pedidas.
- **Datas:** são enviadas em ISO 8601; exemplos usam datas futuras de 2030 para facilitar a demonstração.
- **Front-end:** o HTML/CSS da Sprint 1 segue como protótipo estático; a Sprint 2 exige API e modelo, não explicitamente integração visual.

## Validação

Os testes da pasta `src/test/java` cobrem cadastro, erros HTTP, conflito de agenda, compatibilidade entre especialidades, transições de consulta e emergência, cirurgia e lotação/alta. Execute `./mvnw test` ou `mvn test`.
