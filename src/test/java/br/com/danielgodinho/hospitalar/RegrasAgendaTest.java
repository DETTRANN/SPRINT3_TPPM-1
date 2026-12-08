package br.com.danielgodinho.hospitalar;

import br.com.danielgodinho.hospitalar.dominio.*;
import br.com.danielgodinho.hospitalar.servico.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class RegrasAgendaTest {
    @Test void intervalosSobrepostosEConsecutivos() {
        var inicio = LocalDateTime.of(2030, 1, 1, 10, 0);
        assertTrue(RegrasAgenda.sobrepoe(inicio, inicio.plusHours(1), inicio.plusMinutes(30), inicio.plusHours(2)));
        assertFalse(RegrasAgenda.sobrepoe(inicio, inicio.plusHours(1), inicio.plusHours(1), inicio.plusHours(2)));
    }

    @Test void capacidadeMaximaDoQuarto() {
        var quarto = new Quarto("201", 2, 2, TipoQuarto.COLETIVO);
        assertTrue(quarto.temVaga(1));
        assertFalse(quarto.temVaga(2));
        assertEquals(1, quarto.vagasLivres(1));
    }

    @Test void criteriosReutilizaveis() {
        var dados = List.of(3, 1, 2, 4);
        assertEquals(List.of(2, 4), ConsultasFuncionais.filtrar(dados, n -> n % 2 == 0, Comparator.naturalOrder()));
        assertEquals(2, ConsultasFuncionais.contar(dados, n -> n > 2));
        assertEquals(Map.of(0, 2L, 1, 2L), ConsultasFuncionais.agrupar(dados, n -> n % 2));
    }
}
