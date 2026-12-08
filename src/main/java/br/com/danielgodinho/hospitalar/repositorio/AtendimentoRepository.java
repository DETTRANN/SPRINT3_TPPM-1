package br.com.danielgodinho.hospitalar.repositorio;

import br.com.danielgodinho.hospitalar.dominio.Atendimento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface AtendimentoRepository extends JpaRepository<Atendimento, UUID> {
    List<Atendimento> findByProfissionalIdAndDataHora(UUID profissionalId, LocalDateTime dataHora);
    boolean existsByPacienteId(UUID pacienteId);
    boolean existsByProfissionalId(UUID profissionalId);
}
