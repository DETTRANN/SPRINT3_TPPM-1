package br.com.danielgodinho.hospitalar.repositorio;

import br.com.danielgodinho.hospitalar.dominio.SalaCirurgica;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.UUID;

public interface SalaCirurgicaRepository extends JpaRepository<SalaCirurgica, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from SalaCirurgica s where s.id = :id")
    Optional<SalaCirurgica> buscarComBloqueio(@Param("id") UUID id);
}
