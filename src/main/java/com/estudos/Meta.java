package com.estudos;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Meta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String materia;
    private int minutosAlvo;
    private LocalDate prazo;

    private String usuario;

    protected Meta() {}

    public Meta(String materia, int minutosAlvo, LocalDate prazo) {
        this.materia = materia;
        this.minutosAlvo = minutosAlvo;
        this.prazo = prazo;
    }

    public void definirDono(String usuario) { this.usuario = usuario; }

    public void atualizar(String materia, int minutosAlvo, LocalDate prazo) {
        this.materia = materia;
        this.minutosAlvo = minutosAlvo;
        this.prazo = prazo;
    }

    public Long getId() { return id; }
    public String getMateria() { return materia; }
    public int getMinutosAlvo() { return minutosAlvo; }
    public LocalDate getPrazo() { return prazo; }
}
