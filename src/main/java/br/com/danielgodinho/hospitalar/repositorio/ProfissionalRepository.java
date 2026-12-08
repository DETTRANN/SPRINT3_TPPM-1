package br.com.danielgodinho.hospitalar.repositorio;

import br.com.danielgodinho.hospitalar.dominio.ProfissionalSaude;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.UUID;

public interface ProfissionalRepository extends JpaRepository<ProfissionalSaude, UUID> {
    Optional<ProfissionalSaude> findByRegistroProfissional(String registroProfissional);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from ProfissionalSaude p where p.id = :id")
    Optional<ProfissionalSaude> buscarComBloqueio(@Param("id") UUID id);
}
