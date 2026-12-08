package br.com.danielgodinho.hospitalar.servico;

import br.com.danielgodinho.hospitalar.api.ApiMapper;
import br.com.danielgodinho.hospitalar.dominio.*;
import br.com.danielgodinho.hospitalar.repositorio.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import static br.com.danielgodinho.hospitalar.api.ApiDtos.*;

@Service
@Transactional(readOnly = true)
public class CadastroService {
    private final PacienteRepository pacientes;
    private final ProfissionalRepository profissionais;
    private final QuartoRepository quartos;
    private final AtendimentoRepository atendimentos;
    private final InternacaoRepository internacoes;
    private final EncaminhamentoRepository encaminhamentos;

    public CadastroService(PacienteRepository pacientes, ProfissionalRepository profissionais,
                           QuartoRepository quartos, AtendimentoRepository atendimentos,
                           InternacaoRepository internacoes, EncaminhamentoRepository encaminhamentos) {
        this.pacientes = pacientes;
        this.profissionais = profissionais;
        this.quartos = quartos;
        this.atendimentos = atendimentos;
        this.internacoes = internacoes;
        this.encaminhamentos = encaminhamentos;
    }

    public Paciente buscarPaciente(UUID id) {
        return pacientes.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Paciente"));
    }

    public Paciente buscarPacienteComBloqueio(UUID id) {
        return pacientes.buscarComBloqueio(id).orElseThrow(() -> new RecursoNaoEncontradoException("Paciente"));
    }

    public ProfissionalSaude buscarProfissional(UUID id) {
        return profissionais.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Profissional"));
    }

    public Quarto buscarQuarto(UUID id) {
        return quartos.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Quarto"));
    }

    public List<PacienteSaida> listarPacientes() {
        return pacientes.findAll().stream().map(ApiMapper::paciente).toList();
    }

    @Transactional
    public PacienteSaida criarPaciente(PacienteEntrada e) {
        String cpf = normalizarCpf(e.cpf());
        validarCpfUnico(cpf, null);
        return ApiMapper.paciente(pacientes.save(new Paciente(e.nome(), cpf, e.dataNascimento(),
                e.telefone(), e.endereco(), e.email())));
    }

    @Transactional
    public PacienteSaida atualizarPaciente(UUID id, PacienteEntrada e) {
        Paciente p = buscarPaciente(id);
        String cpf = normalizarCpf(e.cpf());
        validarCpfUnico(cpf, id);
        p.atualizar(e.nome(), cpf, e.dataNascimento(), e.telefone(), e.endereco(), e.email());
        return ApiMapper.paciente(p);
    }

    @Transactional
    public void excluirPaciente(UUID id) {
        buscarPaciente(id);
        if (atendimentos.existsByPacienteId(id) || internacoes.existsByPacienteId(id)
                || encaminhamentos.existsByPacienteId(id))
            throw new RegraNegocioException("Paciente possui histórico; exclusão bloqueada");
        pacientes.deleteById(id);
    }

    private String normalizarCpf(String cpf) {
        String digitos = cpf.replaceAll("\\D", "");
        if (digitos.length() != 11) throw new IllegalArgumentException("CPF deve conter 11 dígitos");
        return digitos;
    }

    private void validarCpfUnico(String cpf, UUID idAtual) {
        pacientes.findByCpf(cpf).ifPresent(p -> {
            if (!p.getId().equals(idAtual)) throw new RegraNegocioException("CPF já cadastrado");
        });
    }

    public List<ProfissionalSaida> listarProfissionais(String especialidade) {
        return profissionais.findAll().stream()
                .filter(p -> especialidade == null || (p.getEspecialidade() != null && p.getEspecialidade().equalsIgnoreCase(especialidade.trim()))
                        || (p.getAreaCirurgica() != null && p.getAreaCirurgica().equalsIgnoreCase(especialidade.trim())))
                .map(ApiMapper::profissional).toList();
    }

    @Transactional
    public ProfissionalSaida criarProfissional(ProfissionalEntrada e) {
        validarRegistroUnico(e.registroProfissional(), null);
        ProfissionalSaude p = switch (e.categoria()) {
            case CLINICO_GERAL -> new ClinicoGeral(e.nome(), e.registroProfissional(), e.telefone(), e.email());
            case ESPECIALISTA -> new MedicoEspecialista(e.nome(), e.registroProfissional(), e.telefone(),
                    e.email(), e.especialidade());
            case CIRURGIAO -> new Cirurgiao(e.nome(), e.registroProfissional(), e.telefone(),
                    e.email(), e.areaCirurgica());
        };
        return ApiMapper.profissional(profissionais.save(p));
    }

    @Transactional
    public ProfissionalSaida atualizarProfissional(UUID id, ProfissionalEntrada e) {
        ProfissionalSaude p = buscarProfissional(id);
        if (p.getCategoria() != e.categoria())
            throw new RegraNegocioException("Categoria de profissional não pode ser alterada após cadastro");
        validarRegistroUnico(e.registroProfissional(), id);
        p.atualizar(e.nome(), e.registroProfissional(), e.telefone(), e.email());
        if (p instanceof MedicoEspecialista especialista) especialista.alterarEspecialidade(e.especialidade());
        if (p instanceof Cirurgiao cirurgiao) cirurgiao.alterarAreaCirurgica(e.areaCirurgica());
        return ApiMapper.profissional(p);
    }

    @Transactional
    public void excluirProfissional(UUID id) {
        buscarProfissional(id);
        if (atendimentos.existsByProfissionalId(id) || internacoes.existsByProfissionalId(id)
                || encaminhamentos.existsByClinicoId(id))
            throw new RegraNegocioException("Profissional possui atendimentos; exclusão bloqueada");
        profissionais.deleteById(id);
    }

    private void validarRegistroUnico(String registro, UUID idAtual) {
        profissionais.findByRegistroProfissional(registro).ifPresent(p -> {
            if (!p.getId().equals(idAtual)) throw new RegraNegocioException("Registro profissional já cadastrado");
        });
    }

    public List<QuartoSaida> listarQuartos() {
        return quartos.findAll().stream().map(this::saidaQuarto).toList();
    }

    public QuartoSaida consultarQuarto(UUID id) { return saidaQuarto(buscarQuarto(id)); }

    public QuartoSaida saidaQuarto(Quarto q) {
        return ApiMapper.quarto(q, internacoes.countByQuartoIdAndDataEfetivaAltaIsNull(q.getId()));
    }

    @Transactional
    public QuartoSaida criarQuarto(QuartoEntrada e) {
        validarNumeroUnico(e.numero(), null);
        Quarto q = quartos.saveAndFlush(new Quarto(e.numero(), e.andar(), e.capacidadeMaxima(), e.tipo()));
        return saidaQuarto(q);
    }

    @Transactional
    public QuartoSaida atualizarQuarto(UUID id, QuartoEntrada e) {
        Quarto q = quartos.buscarComBloqueio(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Quarto"));
        validarNumeroUnico(e.numero(), id);
        long ocupacao = internacoes.countByQuartoIdAndDataEfetivaAltaIsNull(id);
        if (e.capacidadeMaxima() < ocupacao)
            throw new RegraNegocioException("Capacidade não pode ser menor que ocupação atual");
        q.atualizar(e.numero(), e.andar(), e.capacidadeMaxima(), e.tipo());
        return ApiMapper.quarto(q, ocupacao);
    }

    @Transactional
    public void excluirQuarto(UUID id) {
        buscarQuarto(id);
        if (internacoes.existsByQuartoId(id)) throw new RegraNegocioException("Quarto possui histórico; exclusão bloqueada");
        quartos.deleteById(id);
    }

    private void validarNumeroUnico(String numero, UUID idAtual) {
        quartos.findByNumero(numero.trim()).ifPresent(q -> {
            if (!q.getId().equals(idAtual)) throw new RegraNegocioException("Número do quarto já cadastrado");
        });
    }
}
