package br.com.danielgodinho.hospitalar.servico;

import br.com.danielgodinho.hospitalar.api.ApiMapper;
import br.com.danielgodinho.hospitalar.dominio.*;
import br.com.danielgodinho.hospitalar.repositorio.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import static br.com.danielgodinho.hospitalar.api.ApiDtos.*;

@Service
@Transactional(readOnly = true)
public class AgendaService {
    private final CadastroService cadastros;
    private final AtendimentoRepository atendimentos;
    private final ConsultaRepository consultas;
    private final EmergenciaRepository emergencias;
    private final CirurgiaRepository cirurgias;
    private final ProfissionalRepository profissionais;
    private final SalaCirurgicaRepository salas;

    public AgendaService(CadastroService cadastros, AtendimentoRepository atendimentos, ConsultaRepository consultas,
                         EmergenciaRepository emergencias, CirurgiaRepository cirurgias,
                         ProfissionalRepository profissionais, SalaCirurgicaRepository salas) {
        this.cadastros = cadastros;
        this.atendimentos = atendimentos;
        this.consultas = consultas;
        this.emergencias = emergencias;
        this.cirurgias = cirurgias;
        this.profissionais = profissionais;
        this.salas = salas;
    }

    public void verificarHorario(UUID profissional, LocalDateTime horario) {
        verificarConflitos(null, profissional, null, horario, horario.plusMinutes(30));
    }

    private void verificarConflitos(UUID paciente, UUID profissional, UUID sala, LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null || !fim.isAfter(inicio))
            throw new IllegalArgumentException("Intervalo inválido");
        for (Atendimento a : atendimentos.findAll()) {
            if (!RegrasAgenda.ocupa(a) || !RegrasAgenda.sobrepoe(inicio, fim, a.getDataHora(), RegrasAgenda.fim(a))) continue;
            if (profissional.equals(a.getProfissional().getId()))
                throw new AtendimentoIndisponivelException("Profissional já possui atendimento neste período");
            if (paciente != null && paciente.equals(a.getPaciente().getId()))
                throw new AtendimentoIndisponivelException("Paciente já possui atendimento neste período");
            if (sala != null && a instanceof ProcedimentoCirurgico c && c.getSala() != null && sala.equals(c.getSala().getId()))
                throw new AtendimentoIndisponivelException("Sala cirúrgica já reservada neste período");
        }
    }

    public List<ConsultaSaida> listarConsultas() { return consultas.findAll().stream().map(ApiMapper::consulta).toList(); }

    public ConsultaSaida consultar(UUID id) { return ApiMapper.consulta(buscarConsulta(id)); }

    private Consulta buscarConsulta(UUID id) {
        return consultas.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Consulta"));
    }

    @Transactional
    public ConsultaSaida agendarConsulta(ConsultaEntrada e) {
        Paciente paciente = cadastros.buscarPacienteComBloqueio(e.pacienteId());
        ProfissionalSaude profissional = profissionais.buscarComBloqueio(e.profissionalId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Profissional"));
        verificarConflitos(paciente.getId(), profissional.getId(), null, e.dataHora(), e.dataHora().plusMinutes(30));
        Consulta c = switch (e.tipo()) {
            case ROTINA -> new ConsultaRotina(paciente, profissional, e.dataHora(), e.motivo());
            case ESPECIALIZADA -> new ConsultaEspecializada(paciente, profissional, e.dataHora(),
                    e.motivo(), e.especialidadeSolicitada());
        };
        c.validarCondicoes();
        return ApiMapper.consulta(consultas.save(c));
    }

    @Transactional
    public ConsultaSaida mudarSituacaoConsulta(UUID id, SituacaoConsultaEntrada e) {
        Consulta c = buscarConsulta(id);
        c.mudarSituacao(e.situacao(), e.observacoes());
        return ApiMapper.consulta(c);
    }

    @Transactional
    public ConsultaSaida atualizarObservacoesConsulta(UUID id, ObservacoesEntrada e) {
        Consulta c = buscarConsulta(id);
        c.atualizarObservacoes(e.observacoes());
        return ApiMapper.consulta(c);
    }

    public List<EmergenciaSaida> listarEmergencias() {
        return emergencias.findAll().stream().sorted(java.util.Comparator.comparing(AtendimentoEmergencia::getPrioridade).reversed().thenComparing(Atendimento::getDataHora)).map(ApiMapper::emergencia).toList();
    }

    public EmergenciaSaida consultarEmergencia(UUID id) { return ApiMapper.emergencia(buscarEmergencia(id)); }

    private AtendimentoEmergencia buscarEmergencia(UUID id) {
        return emergencias.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Emergência"));
    }

    @Transactional
    public EmergenciaSaida registrarEmergencia(EmergenciaEntrada e) {
        Paciente paciente = cadastros.buscarPacienteComBloqueio(e.pacienteId());
        ProfissionalSaude profissional = profissionais.buscarComBloqueio(e.profissionalId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Profissional"));
        verificarConflitos(paciente.getId(), profissional.getId(), null, e.dataHora(), e.dataHora().plusMinutes(30));
        AtendimentoEmergencia a = new AtendimentoEmergencia(paciente, profissional, e.dataHora(), e.prioridade());
        return ApiMapper.emergencia(emergencias.save(a));
    }

    @Transactional
    public EmergenciaSaida mudarSituacaoEmergencia(UUID id, SituacaoEmergenciaEntrada e) {
        AtendimentoEmergencia a = buscarEmergencia(id);
        a.mudarSituacao(e.situacao(), e.observacoes());
        return ApiMapper.emergencia(a);
    }

    public List<CirurgiaSaida> listarCirurgias() {
        return cirurgias.findAll().stream().map(ApiMapper::cirurgia).toList();
    }

    public CirurgiaSaida consultarCirurgia(UUID id) { return ApiMapper.cirurgia(buscarCirurgia(id)); }

    private ProcedimentoCirurgico buscarCirurgia(UUID id) {
        return cirurgias.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Cirurgia"));
    }

    @Transactional
    public CirurgiaSaida agendarCirurgia(CirurgiaEntrada e) {
        Paciente paciente = cadastros.buscarPacienteComBloqueio(e.pacienteId());
        ProfissionalSaude profissional = profissionais.buscarComBloqueio(e.cirurgiaoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Profissional"));
        SalaCirurgica sala = salas.buscarComBloqueio(e.salaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Sala cirúrgica"));
        verificarConflitos(paciente.getId(), profissional.getId(), sala.getId(), e.dataHoraPrevista(), e.dataHoraFim());
        ProcedimentoCirurgico c = new ProcedimentoCirurgico(paciente, profissional, e.dataHoraPrevista(),
                e.descricao(), e.tipoCirurgia(), e.observacoesPreOperatorias());
        c.reservarSala(sala, e.dataHoraFim());
        return ApiMapper.cirurgia(cirurgias.save(c));
    }

    @Transactional
    public CirurgiaSaida iniciarCirurgia(UUID id, IniciarCirurgiaEntrada e) {
        ProcedimentoCirurgico c = buscarCirurgia(id);
        c.iniciar(e.dataHoraEfetiva());
        return ApiMapper.cirurgia(c);
    }

    @Transactional
    public CirurgiaSaida concluirCirurgia(UUID id, ConcluirCirurgiaEntrada e) {
        ProcedimentoCirurgico c = buscarCirurgia(id);
        c.concluir(e.observacoesPosOperatorias());
        return ApiMapper.cirurgia(c);
    }

    @Transactional
    public CirurgiaSaida cancelarCirurgia(UUID id) {
        ProcedimentoCirurgico c = buscarCirurgia(id);
        c.cancelar();
        return ApiMapper.cirurgia(c);
    }
}
