package com.estudos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class UsuarioController {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public UsuarioController(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    record Cadastro(@NotNull @Pattern(regexp = "[a-z0-9_]{3,30}") String login,
                    @NotNull @Pattern(regexp = "[\\x20-\\x7E]{8,64}") String senha) {}

    @PostMapping("/api/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    void cadastrar(@Valid @RequestBody Cadastro c) {
        if (usuarios.existsByLogin(c.login())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Usuário já existe");
        }
        usuarios.save(new Usuario(c.login(), encoder.encode(c.senha())));
    }
}
