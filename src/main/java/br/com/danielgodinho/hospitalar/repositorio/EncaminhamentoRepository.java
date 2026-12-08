package br.com.danielgodinho.hospitalar.repositorio;

import br.com.danielgodinho.hospitalar.dominio.Encaminhamento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface EncaminhamentoRepository extends JpaRepository<Encaminhamento, UUID> {
    boolean existsByPacienteId(UUID pacienteId);
    boolean existsByClinicoId(UUID clinicoId);
}
