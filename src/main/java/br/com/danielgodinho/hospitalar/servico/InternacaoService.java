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
public class InternacaoService {
    private final CadastroService cadastros;
    private final InternacaoRepository internacoes;
    private final QuartoRepository quartos;

    public InternacaoService(CadastroService cadastros, InternacaoRepository internacoes, QuartoRepository quartos) {
        this.cadastros = cadastros;
        this.internacoes = internacoes;
        this.quartos = quartos;
    }

    public List<InternacaoSaida> listar() { return internacoes.findAll().stream().map(ApiMapper::internacao).toList(); }

    public InternacaoSaida consultar(UUID id) { return ApiMapper.internacao(buscar(id)); }

    private Internacao buscar(UUID id) {
        return internacoes.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Internação"));
    }

    @Transactional
    public InternacaoSaida admitir(InternacaoEntrada e) {
        Paciente paciente = cadastros.buscarPacienteComBloqueio(e.pacienteId());
        ProfissionalSaude profissional = cadastros.buscarProfissional(e.profissionalId());
        Quarto quarto = quartos.buscarComBloqueio(e.quartoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Quarto"));
        if (internacoes.existsByPacienteIdAndDataEfetivaAltaIsNull(paciente.getId()))
            throw new RegraNegocioException("Paciente já está internado");
        long ocupacao = internacoes.countByQuartoIdAndDataEfetivaAltaIsNull(quarto.getId());
        if (!quarto.temVaga(ocupacao)) throw new QuartoSemVagasException("Quarto sem vagas disponíveis");
        Internacao i = new Internacao(paciente, profissional, quarto, e.dataEntrada(),
                e.dataPrevistaAlta(), e.observacoes());
        return ApiMapper.internacao(internacoes.save(i));
    }

    @Transactional
    public InternacaoSaida darAlta(UUID id, AltaEntrada e) {
        Internacao i = internacoes.buscarComBloqueio(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Internação"));
        quartos.buscarComBloqueio(i.getQuarto().getId()).orElseThrow(() -> new RecursoNaoEncontradoException("Quarto"));
        i.darAlta(e.dataEfetivaAlta());
        return ApiMapper.internacao(i);
    }

    @Transactional
    public InternacaoSaida atualizarObservacoes(UUID id, ObservacoesEntrada e) {
        Internacao i = buscar(id);
        i.atualizarObservacoes(e.observacoes());
        return ApiMapper.internacao(i);
    }
}
