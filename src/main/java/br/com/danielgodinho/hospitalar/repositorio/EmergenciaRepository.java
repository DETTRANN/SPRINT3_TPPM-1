package br.com.danielgodinho.hospitalar.repositorio;

import br.com.danielgodinho.hospitalar.dominio.AtendimentoEmergencia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface EmergenciaRepository extends JpaRepository<AtendimentoEmergencia, UUID> { }
