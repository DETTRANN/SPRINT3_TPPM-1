# Sprint 3 — Sistema Hospitalar

## Execução

Requisitos: JDK 17 ou superior, Docker (ou PostgreSQL local) e acesso ao Maven Central.

1. `docker compose up -d`
2. Windows: `mvnw.cmd clean verify` e `mvnw.cmd spring-boot:run`.
   Linux/macOS: `./mvnw clean verify` e `./mvnw spring-boot:run`.
3. Acesse http://localhost:8080/app/index.html. O front-end é servido pelo Spring Boot, na mesma origem da API.
4. Cadastre pacientes, profissionais, quartos e salas antes de registrar atendimentos.

As configurações de banco da Sprint 2 foram preservadas. Para dados de demonstração, use um banco separado de qualquer base real.

## Regras

- Bloqueios pessimistas por paciente, profissional, quarto e sala evitam conflitos entre solicitações simultâneas.
- Consultas e emergências usam intervalo de 30 minutos, pois o modelo original só registrava o horário de início. Cirurgias novas exigem sala e fim previsto; cirurgias antigas sem sala mantêm seu histórico e usam uma hora como intervalo padrão.
- Horários consecutivos são aceitos. Atendimentos concluídos e cancelados não ocupam agenda.
- Uma internação ativa por paciente. Alta efetiva encerra a ocupação sem apagar o histórico.
- Exceções específicas são subclasses de RegraNegocioException e são convertidas em HTTP 409 pelo tratamento existente.
- Predicate, Comparator e Function são usados na filtragem, ordenação e agregação.
- Indicadores por período usam a data registrada do atendimento; consultas realizadas são as concluídas. Quartos vazios e ocupados são contagens mutuamente exclusivas; quartos com vagas também incluem quartos coletivos parcialmente ocupados.

## Rotas adicionadas

- `GET /atendimentos?pacienteId=...&profissionalId=...&situacao=...`
- `GET /consultas?pacienteId=...&profissionalId=...&situacao=...`
- `GET /quartos?disponiveis=true`
- `GET /emergencias` (maior prioridade primeiro)
- `GET /indicadores?inicio=2030-01-01&fim=2030-12-31`
- `GET /salas` e `POST /salas` com `{"numero":"S01"}`
- `POST /cirurgias` passa a exigir `salaId` e `dataHoraFim`, além dos campos anteriores.

## Validação

Execute o Maven antes de publicar. Os testes originais foram mantidos, com a adaptação do cadastro de sala nos testes de cirurgia. Novos testes verificam intervalos, capacidade e interfaces funcionais. Este material não contém resultados de testes executados nesta etapa.
