package br.com.danielgodinho.hospitalar.servico;

import br.com.danielgodinho.hospitalar.api.ApiMapper;
import br.com.danielgodinho.hospitalar.dominio.*;
import br.com.danielgodinho.hospitalar.repositorio.EncaminhamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import static br.com.danielgodinho.hospitalar.api.ApiDtos.*;

@Service
@Transactional(readOnly = true)
public class EncaminhamentoService {
    private final CadastroService cadastros;
    private final EncaminhamentoRepository encaminhamentos;

    public EncaminhamentoService(CadastroService cadastros, EncaminhamentoRepository encaminhamentos) {
        this.cadastros = cadastros;
        this.encaminhamentos = encaminhamentos;
    }

    public List<EncaminhamentoSaida> listar() {
        return encaminhamentos.findAll().stream().map(ApiMapper::encaminhamento).toList();
    }

    @Transactional
    public EncaminhamentoSaida criar(EncaminhamentoEntrada e) {
        Paciente paciente = cadastros.buscarPaciente(e.pacienteId());
        ProfissionalSaude profissional = cadastros.buscarProfissional(e.clinicoId());
        if (!(profissional instanceof ClinicoGeral clinico))
            throw new RegraNegocioException("Somente clínico geral pode realizar encaminhamento neste fluxo");
        Encaminhamento encaminhamento = clinico.encaminhar(paciente, e.especialidadeDestino(),
                e.justificativa(), e.dataHora());
        return ApiMapper.encaminhamento(encaminhamentos.save(encaminhamento));
    }
}
