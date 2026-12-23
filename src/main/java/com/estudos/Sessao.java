package com.estudos;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Sessao {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Meta meta;
    private int minutos;
    private LocalDate data;

    protected Sessao() {}

    public Sessao(Meta meta, int minutos, LocalDate data) {
        this.meta = meta;
        this.minutos = minutos;
        this.data = data;
    }

    public Long getId() { return id; }
    public Meta getMeta() { return meta; }
    public int getMinutos() { return minutos; }
    public LocalDate getData() { return data; }
}
