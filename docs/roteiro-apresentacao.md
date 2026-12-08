# Roteiro rápido para apresentar ao professor

## O que foi feito

"Na Sprint 1 a gente tinha feito a modelagem do sistema hospitalar e as telas estáticas. Agora, na Sprint 2, eu implementei o backend em Java com Spring Boot. Criei as classes das entidades e os endpoints para pacientes, profissionais, consultas, internações e quartos. Também acrescentei as categorias de médicos e os tipos de atendimento, com herança para reaproveitar o código."

## Como explicar as regras

- **Consultas:** situações são enums e só mudam em uma sequência permitida. Uma consulta concluída não volta para agendada.
- **Profissionais:** consulta especializada só pode ser atendida por médico com a especialidade compatível; cirurgia exige cirurgião.
- **Encaminhamentos:** clínico geral pode encaminhar um paciente para atendimento especializado, registrando área e justificativa.
- **Cirurgias:** só podem ser concluídas depois de iniciadas.
- **Quartos:** ocupação é calculada pelas internações ativas, sem ultrapassar capacidade; alta libera vaga.
- **Histórico:** consulta concluída e internações ficam ligadas ao paciente.
- **Banco:** PostgreSQL, organizado nas camadas controller, service, repository e model.

## Demonstração de 2 minutos

1. Execute `docker compose up -d` e `./mvnw spring-boot:run`.
2. Abra `http://localhost:8080/` e mostre a lista de rotas.
3. Use `docs/exemplos-api.http` para criar paciente, profissional e quarto.
4. Agende uma consulta e tente agendar outra no mesmo horário. O sistema deve devolver `409`.
5. Confirme, inicie e conclua a consulta, depois consulte `/pacientes/{id}/historico`.
6. Mostre o diagrama atualizado em `docs/Diagrama_de_Classes_Sprint_2.pdf`.

## Observação

O front-end da Sprint 1 permaneceu como protótipo. A Sprint 2 foi focada na API e na implementação das regras de negócio, conforme o PDF.
