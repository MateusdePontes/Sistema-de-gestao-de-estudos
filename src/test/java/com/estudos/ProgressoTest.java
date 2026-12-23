package com.estudos;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ProgressoTest {
    private final LocalDate hoje = LocalDate.of(2026, 12, 22);

    @Test
    void calculaPercentual() {
        var p = Progresso.calcular(new Meta("Java", 200, hoje), 50, hoje);
        assertEquals(25.0, p.percentual());
        assertEquals("EM_ANDAMENTO", p.situacao());
    }

    @Test
    void marcaMetaAtrasada() {
        var p = Progresso.calcular(new Meta("SQL", 100, hoje.minusDays(1)), 10, hoje);
        assertEquals("ATRASADA", p.situacao());
    }
}
