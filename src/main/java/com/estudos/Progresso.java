package com.estudos;

import java.time.LocalDate;

public record Progresso(Long id, String materia, int minutosFeitos, int minutosAlvo,
                        double percentual, String situacao, LocalDate prazo) {

    static Progresso calcular(Meta meta, int feitos, LocalDate hoje) {
        double percentual = Math.min(100.0, feitos * 100.0 / meta.getMinutosAlvo());
        String situacao = feitos >= meta.getMinutosAlvo() ? "CONCLUIDA"
                : hoje.isAfter(meta.getPrazo()) ? "ATRASADA" : "EM_ANDAMENTO";
        return new Progresso(meta.getId(), meta.getMateria(), feitos,
                meta.getMinutosAlvo(), percentual, situacao, meta.getPrazo());
    }
}
