package br.com.danielgodinho.hospitalar.repositorio;

import br.com.danielgodinho.hospitalar.dominio.Internacao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface InternacaoRepository extends JpaRepository<Internacao, UUID> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select i from Internacao i where i.id = :id")
    java.util.Optional<Internacao> buscarComBloqueio(@org.springframework.data.repository.query.Param("id") UUID id);
    long countByQuartoIdAndDataEfetivaAltaIsNull(UUID quartoId);
    boolean existsByPacienteIdAndDataEfetivaAltaIsNull(UUID pacienteId);
    boolean existsByPacienteId(UUID pacienteId);
    boolean existsByProfissionalId(UUID profissionalId);
    boolean existsByQuartoId(UUID quartoId);
    List<Internacao> findByPacienteId(UUID pacienteId);
}
