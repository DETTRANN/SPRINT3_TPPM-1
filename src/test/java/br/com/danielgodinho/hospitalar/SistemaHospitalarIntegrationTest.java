package br.com.danielgodinho.hospitalar;

import br.com.danielgodinho.hospitalar.repositorio.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SistemaHospitalarIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired AtendimentoRepository atendimentos;
    @Autowired InternacaoRepository internacoes;
    @Autowired EncaminhamentoRepository encaminhamentos;
    @Autowired QuartoRepository quartos;
    @Autowired ProfissionalRepository profissionais;
    @Autowired PacienteRepository pacientes;
    @Autowired SalaCirurgicaRepository salas;

    @BeforeEach
    void limparBanco() {
        encaminhamentos.deleteAll();
        internacoes.deleteAll();
        atendimentos.deleteAll();
        salas.deleteAll();
        quartos.deleteAll();
        profissionais.deleteAll();
        pacientes.deleteAll();
    }

    private JsonNode postJson(String rota, String corpo) throws Exception {
        MvcResult r = mvc.perform(post(rota).contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated()).andReturn();
        return json.readTree(r.getResponse().getContentAsString());
    }

    private JsonNode patchJson(String rota, String corpo) throws Exception {
        MvcResult r = mvc.perform(patch(rota).contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isOk()).andReturn();
        return json.readTree(r.getResponse().getContentAsString());
    }

    private JsonNode getJson(String rota) throws Exception {
        MvcResult r = mvc.perform(get(rota)).andExpect(status().isOk()).andReturn();
        return json.readTree(r.getResponse().getContentAsString());
    }

    private String paciente(String cpf) throws Exception {
        return postJson("/pacientes", """
                {"nome":"Paciente Teste","cpf":"%s","dataNascimento":"1998-03-12",
                "telefone":"31999999999","endereco":"Rua A, 10","email":"paciente@teste.com"}
                """.formatted(cpf)).get("id").asText();
    }

    private String profissional(String registro, String categoria, String especialidade, String area) throws Exception {
        return postJson("/profissionais", """
                {"nome":"Dra Teste","registroProfissional":"%s","telefone":"31988888888",
                "email":"medica@teste.com","categoria":"%s","especialidade":"%s","areaCirurgica":"%s"}
                """.formatted(registro, categoria, especialidade, area)).get("id").asText();
    }

    @Test
    void consultaTemFluxoValidoSemConflitosEEntraNoHistorico() throws Exception {
        String p = paciente("12345678901");
        String med = profissional("CRM1", "CLINICO_GERAL", "", "");
        String corpo = """
                {"pacienteId":"%s","profissionalId":"%s","dataHora":"2030-05-01T10:00:00",
                "tipo":"ROTINA","motivo":"Avaliação inicial"}
                """.formatted(p, med);
        String id = postJson("/consultas", corpo).get("id").asText();

        mvc.perform(post("/consultas").contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isConflict());
        assertThat(patchJson("/consultas/" + id + "/situacao", "{" +
                "\"situacao\":\"CONFIRMADA\"}").get("situacao").asText()).isEqualTo("CONFIRMADA");
        patchJson("/consultas/" + id + "/situacao", "{\"situacao\":\"EM_ATENDIMENTO\"}");
        patchJson("/consultas/" + id + "/situacao", "{\"situacao\":\"CONCLUIDA\"," +
                "\"observacoes\":\"Sem intercorrências\"}");
        mvc.perform(patch("/consultas/" + id + "/situacao").contentType(MediaType.APPLICATION_JSON)
                .content("{\"situacao\":\"AGENDADA\"}"))
                .andExpect(status().isConflict());
        assertThat(getJson("/pacientes/" + p + "/historico").get("consultasConcluidas").size()).isEqualTo(1);
    }

    @Test
    void consultaEspecializadaExigeProfissionalDaArea() throws Exception {
        String p = paciente("12345678902");
        String cardiologista = profissional("CRM2", "ESPECIALISTA", "Cardiologia", "");
        String base = """
                {"pacienteId":"%s","profissionalId":"%s","dataHora":"2030-05-02T09:00:00",
                "tipo":"ESPECIALIZADA","motivo":"Dor no peito","especialidadeSolicitada":"%s"}
                """;
        mvc.perform(post("/consultas").contentType(MediaType.APPLICATION_JSON)
                .content(base.formatted(p, cardiologista, "Neurologia"))).andExpect(status().isConflict()).andExpect(jsonPath("$.codigo").value("ProfissionalIncompativelException"));
        assertThat(postJson("/consultas", base.formatted(p, cardiologista, "Cardiologia"))
                .get("tipo").asText()).isEqualTo("ESPECIALIZADA");
        assertThat(getJson("/profissionais?especialidade=Cardiologia").size()).isEqualTo(1);
        assertThat(getJson("/profissionais?especialidade=Ortopedia").size()).isZero();
    }

    @Test
    void cirurgiaNaoConcluiAntesDeIniciarEEmergenciaSeguePrioridade() throws Exception {
        String p = paciente("12345678903");
        String c = profissional("CRM3", "CIRURGIAO", "", "Ortopedia");
        String sala = postJson("/salas", "{\"numero\":\"S01\"}").get("id").asText();
        String id = postJson("/cirurgias", """
                {"pacienteId":"%s","cirurgiaoId":"%s","dataHoraPrevista":"2030-07-11T14:00:00",
                "descricao":"Reparo ligamentar","tipoCirurgia":"Ortopédica",
                "observacoesPreOperatorias":"Jejum","salaId":"%s","dataHoraFim":"2030-07-11T15:00:00"}
                """.formatted(p, c, sala)).get("id").asText();
        mvc.perform(patch("/cirurgias/" + id + "/concluir").contentType(MediaType.APPLICATION_JSON)
                .content("{} ")).andExpect(status().isConflict());
        patchJson("/cirurgias/" + id + "/iniciar", "{\"dataHoraEfetiva\":\"2030-07-11T14:02:00\"}");
        assertThat(patchJson("/cirurgias/" + id + "/concluir",
                "{\"observacoesPosOperatorias\":\"Recuperação normal\"}")
                .get("situacao").asText()).isEqualTo("CONCLUIDO");

        String e = postJson("/emergencias", """
                {"pacienteId":"%s","profissionalId":"%s","dataHora":"2030-07-11T16:00:00",
                "prioridade":"CRITICA"}
                """.formatted(p, c, sala)).get("id").asText();
        assertThat(getJson("/emergencias/" + e).get("situacao").asText()).isEqualTo("AGUARDANDO_AVALIACAO");
        patchJson("/emergencias/" + e + "/situacao", "{\"situacao\":\"EM_ATENDIMENTO\"}");
        assertThat(patchJson("/emergencias/" + e + "/situacao",
                "{\"situacao\":\"CONCLUIDO\",\"observacoes\":\"Estabilizado\"}")
                .get("situacao").asText()).isEqualTo("CONCLUIDO");
    }

    @Test
    void internacaoRespeitaCapacidadeEAltaLiberaVaga() throws Exception {
        String p1 = paciente("12345678904");
        String p2 = paciente("12345678905");
        String medico = profissional("CRM4", "CLINICO_GERAL", "", "");
        String q = postJson("/quartos", """
                {"numero":"201","andar":2,"capacidadeMaxima":1,"tipo":"INDIVIDUAL"}
                """).get("id").asText();
        String base = """
                {"pacienteId":"%s","profissionalId":"%s","quartoId":"%s",
                "dataEntrada":"2030-01-01","dataPrevistaAlta":"2030-01-05"}
                """;
        String id = postJson("/internacoes", base.formatted(p1, medico, q)).get("id").asText();
        assertThat(getJson("/quartos/" + q).get("vagasLivres").asInt()).isZero();
        mvc.perform(post("/internacoes").contentType(MediaType.APPLICATION_JSON)
                .content(base.formatted(p2, medico, q))).andExpect(status().isConflict()).andExpect(jsonPath("$.codigo").value("QuartoSemVagasException"));
        patchJson("/internacoes/" + id + "/alta", "{\"dataEfetivaAlta\":\"2030-01-04\"}");
        assertThat(getJson("/quartos/" + q).get("vagasLivres").asInt()).isEqualTo(1);
        postJson("/internacoes", base.formatted(p2, medico, q));
        assertThat(getJson("/pacientes/" + p1 + "/historico").get("internacoes").size()).isEqualTo(1);
    }

    @Test
    void apiRetornaErrosCoerentes() throws Exception {
        mvc.perform(get("/pacientes/" + UUID.randomUUID())).andExpect(status().isNotFound());
        mvc.perform(post("/quartos").contentType(MediaType.APPLICATION_JSON)
                .content("{\"numero\":\"3\",\"andar\":1,\"capacidadeMaxima\":0,\"tipo\":\"UTI\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/pacientes").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"\",\"cpf\":\"123\"}"))
                .andExpect(status().isBadRequest());
        assertThat(getJson("/").get("projeto").asText()).contains("Sistema Hospitalar");
    }

    @Test
    void cancelamentoLiberaAgendaENaoEntraNoHistoricoDeConsultas() throws Exception {
        String p = paciente("12345678906");
        String med = profissional("CRM6", "CLINICO_GERAL", "", "");
        String corpo = """
                {"pacienteId":"%s","profissionalId":"%s","dataHora":"2030-06-10T15:00:00",
                "tipo":"ROTINA","motivo":"Primeira consulta"}
                """.formatted(p, med);
        String id = postJson("/consultas", corpo).get("id").asText();
        patchJson("/consultas/" + id + "/situacao", "{\"situacao\":\"CANCELADA\"}");
        postJson("/consultas", corpo);
        assertThat(getJson("/pacientes/" + p + "/historico").get("consultasConcluidas").size()).isZero();
        mvc.perform(patch("/consultas/" + id + "/situacao").contentType(MediaType.APPLICATION_JSON)
                .content("{\"situacao\":\"CONCLUIDA\"}")).andExpect(status().isConflict());
    }

    @Test
    void validacaoDeTipoDoQuartoEDataDaAlta() throws Exception {
        mvc.perform(post("/quartos").contentType(MediaType.APPLICATION_JSON)
                .content("{\"numero\":\"501\",\"andar\":5,\"capacidadeMaxima\":3,\"tipo\":\"UTI\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/quartos").contentType(MediaType.APPLICATION_JSON)
                .content("{\"numero\":\"502\",\"andar\":5,\"capacidadeMaxima\":1,\"tipo\":\"COLETIVO\"}"))
                .andExpect(status().isBadRequest());
        String p = paciente("12345678907");
        String med = profissional("CRM7", "CLINICO_GERAL", "", "");
        String q = postJson("/quartos", """
                {"numero":"503","andar":5,"capacidadeMaxima":1,"tipo":"INDIVIDUAL"}
                """).get("id").asText();
        String id = postJson("/internacoes", """
                {"pacienteId":"%s","profissionalId":"%s","quartoId":"%s",
                "dataEntrada":"2030-08-10","dataPrevistaAlta":"2030-08-12"}
                """.formatted(p, med, q)).get("id").asText();
        mvc.perform(patch("/internacoes/" + id + "/alta").contentType(MediaType.APPLICATION_JSON)
                .content("{\"dataEfetivaAlta\":\"2030-08-09\"}")).andExpect(status().isBadRequest());
        assertThat(getJson("/quartos/" + q).get("ocupacaoAtual").asInt()).isEqualTo(1);
    }

    @Test
    void clinicoGeralPodeEncaminharPacienteParaEspecialidade() throws Exception {
        String p = paciente("12345678908");
        String clinico = profissional("CRM8", "CLINICO_GERAL", "", "");
        String especialista = profissional("CRM9", "ESPECIALISTA", "Neurologia", "");
        String corpo = """
                {"pacienteId":"%s","clinicoId":"%s","especialidadeDestino":"Neurologia",
                "justificativa":"Avaliação neurológica","dataHora":"2030-08-20T10:00:00"}
                """;
        mvc.perform(post("/encaminhamentos").contentType(MediaType.APPLICATION_JSON)
                .content(corpo.formatted(p, especialista))).andExpect(status().isConflict());
        assertThat(postJson("/encaminhamentos", corpo.formatted(p, clinico))
                .get("especialidadeDestino").asText()).isEqualTo("Neurologia");
        assertThat(getJson("/encaminhamentos").size()).isEqualTo(1);
    }

    @Test
    void conflitosPorPacienteProfissionalESala() throws Exception {
        String p1 = paciente("12345678910");
        String p2 = paciente("12345678911");
        String m1 = profissional("CRM10", "CLINICO_GERAL", "", "");
        String m2 = profissional("CRM11", "CLINICO_GERAL", "", "");
        String consulta = """
                {"pacienteId":"%s","profissionalId":"%s","dataHora":"%s","tipo":"ROTINA","motivo":"Teste"}
                """;
        postJson("/consultas", consulta.formatted(p1, m1, "2030-09-01T10:00:00"));
        mvc.perform(post("/consultas").contentType(MediaType.APPLICATION_JSON)
                .content(consulta.formatted(p1, m2, "2030-09-01T10:15:00"))).andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("AtendimentoIndisponivelException"));
        mvc.perform(post("/consultas").contentType(MediaType.APPLICATION_JSON)
                .content(consulta.formatted(p2, m1, "2030-09-01T10:15:00"))).andExpect(status().isConflict());
        postJson("/consultas", consulta.formatted(p1, m2, "2030-09-01T10:30:00"));
        String c1 = profissional("CRM12", "CIRURGIAO", "", "Ortopedia");
        String c2 = profissional("CRM13", "CIRURGIAO", "", "Ortopedia");
        String sala = postJson("/salas", "{\"numero\":\"S02\"}").get("id").asText();
        String cirurgia = """
                {"pacienteId":"%s","cirurgiaoId":"%s","salaId":"%s","dataHoraPrevista":"%s",
                 "dataHoraFim":"%s","descricao":"Teste","tipoCirurgia":"Ortopedia"}
                """;
        postJson("/cirurgias", cirurgia.formatted(p1, c1, sala, "2030-09-01T13:00:00", "2030-09-01T14:30:00"));
        mvc.perform(post("/cirurgias").contentType(MediaType.APPLICATION_JSON)
                .content(cirurgia.formatted(p2, c2, sala, "2030-09-01T14:00:00", "2030-09-01T15:00:00")))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.codigo").value("AtendimentoIndisponivelException"));
        postJson("/cirurgias", cirurgia.formatted(p2, c2, sala, "2030-09-01T14:30:00", "2030-09-01T15:30:00"));
        assertThat(getJson("/atendimentos?pacienteId=" + p1).size()).isEqualTo(3);
        assertThat(getJson("/consultas?profissionalId=" + m1).size()).isEqualTo(1);
        assertThat(getJson("/indicadores?inicio=2030-09-01&fim=2030-09-01").get("porModalidade").get("CIRURGIA").asInt()).isEqualTo(2);
    }

    @Test
    void internacoesSimultaneasMesmoPacienteEmQuartosDistintos() throws Exception {
        String p = paciente("12345678920");
        String med = profissional("CRM20", "CLINICO_GERAL", "", "");
        String q1 = postJson("/quartos", "{\"numero\":\"301\",\"andar\":3,\"capacidadeMaxima\":1,\"tipo\":\"INDIVIDUAL\"}").get("id").asText();
        String q2 = postJson("/quartos", "{\"numero\":\"302\",\"andar\":3,\"capacidadeMaxima\":1,\"tipo\":\"INDIVIDUAL\"}").get("id").asText();
        String corpo = """
                {"pacienteId":"%s","profissionalId":"%s","quartoId":"%s","dataEntrada":"2030-01-01","dataPrevistaAlta":"2030-01-02"}
                """;
        var executor = java.util.concurrent.Executors.newFixedThreadPool(2);
        var inicio = new java.util.concurrent.CountDownLatch(1);
        try {
            java.util.concurrent.Callable<Integer> a = () -> {
                inicio.await();
                return mvc.perform(post("/internacoes").contentType(MediaType.APPLICATION_JSON)
                        .content(corpo.formatted(p, med, q1))).andReturn().getResponse().getStatus();
            };
            java.util.concurrent.Callable<Integer> b = () -> {
                inicio.await();
                return mvc.perform(post("/internacoes").contentType(MediaType.APPLICATION_JSON)
                        .content(corpo.formatted(p, med, q2))).andReturn().getResponse().getStatus();
            };
            var r1 = executor.submit(a);
            var r2 = executor.submit(b);
            inicio.countDown();
            assertThat(java.util.List.of(r1.get(15, java.util.concurrent.TimeUnit.SECONDS), r2.get(15, java.util.concurrent.TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(201, 409);
            assertThat(internacoes.count()).isEqualTo(1);
            assertThat(getJson("/quartos?disponiveis=true").size()).isEqualTo(1);
        } finally { executor.shutdownNow(); }
    }

}
