package com.estudos;

import jakarta.persistence.*;

@Entity
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String login;
    private String senhaHash;

    protected Usuario() {}
    public Usuario(String login, String senhaHash) { this.login = login; this.senhaHash = senhaHash; }
    public String getLogin() { return login; }
    public String getSenhaHash() { return senhaHash; }
}
