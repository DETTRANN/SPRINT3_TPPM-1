package br.com.danielgodinho.hospitalar.repositorio;

import br.com.danielgodinho.hospitalar.dominio.ProcedimentoCirurgico;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface CirurgiaRepository extends JpaRepository<ProcedimentoCirurgico, UUID> { }
