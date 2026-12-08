package br.com.danielgodinho.hospitalar.servico;

import br.com.danielgodinho.hospitalar.api.ApiMapper;
import br.com.danielgodinho.hospitalar.dominio.HistoricoMedico;
import br.com.danielgodinho.hospitalar.repositorio.ConsultaRepository;
import br.com.danielgodinho.hospitalar.repositorio.InternacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
import static br.com.danielgodinho.hospitalar.api.ApiDtos.*;

@Service
@Transactional(readOnly = true)
public class HistoricoService {
    private final CadastroService cadastros;
    private final ConsultaRepository consultas;
    private final InternacaoRepository internacoes;

    public HistoricoService(CadastroService cadastros, ConsultaRepository consultas, InternacaoRepository internacoes) {
        this.cadastros = cadastros;
        this.consultas = consultas;
        this.internacoes = internacoes;
    }

    public HistoricoSaida consultar(UUID pacienteId) {
        HistoricoMedico historico = new HistoricoMedico(cadastros.buscarPaciente(pacienteId),
                consultas.findByPacienteId(pacienteId), internacoes.findByPacienteId(pacienteId));
        return new HistoricoSaida(pacienteId,
                historico.listarConsultas().stream().map(ApiMapper::consulta).toList(),
                historico.listarInternacoes().stream().map(ApiMapper::internacao).toList());
    }
}
