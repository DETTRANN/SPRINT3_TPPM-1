# Resultado da verificação

**Projeto:** Sistema Hospitalar — Sprint 2  
**Aluno:** Daniel Heber de Souza Godinho  
**Data:** 10/11/2026

## Compilação e testes

O projeto foi compilado e empacotado com Maven e Spring Boot 3.5.16.

- **Testes automatizados executados:** 8
- **Falhas:** 0
- **Erros:** 0
- **Ignorados:** 0
- **Resultado:** aprovado

### Cenários verificados

1. Agendamento, conflito de horário, estados da consulta e histórico.
2. Compatibilidade da consulta especializada com o médico e filtro por área.
3. Cirurgia só concluída após início e andamento de emergência com prioridade.
4. Internação respeitando capacidade do quarto e alta liberando vaga.
5. Respostas HTTP para dados inválidos e recurso inexistente.
6. Cancelamento de consulta liberando o horário e bloqueando retorno de estado.
7. Tipos de quarto e rejeição de alta anterior à internação.
8. Encaminhamento de clínico geral para especialista e rejeição de profissional incompatível.

Os testes usam banco H2 em memória, isolado do PostgreSQL da execução normal. Para demonstrar o sistema persistindo dados no PostgreSQL, execute os passos do `README.md` na máquina com Docker.
