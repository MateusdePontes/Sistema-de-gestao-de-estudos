package com.estudos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class EstudoController {
    private final EstudoService service;

    public EstudoController(EstudoService service) {
        this.service = service;
    }

    record NovaMeta(@NotBlank @Size(max = 60) String materia,
                    @Positive @Max(100000) int minutosAlvo,
                    @NotNull @FutureOrPresent LocalDate prazo) {}
    record NovaSessao(@Positive @Max(1440) int minutos, @PastOrPresent LocalDate data) {}

    record EdicaoMeta(@NotBlank @Size(max = 60) String materia,
                      @Positive @Max(100000) int minutosAlvo,
                      @NotNull LocalDate prazo) {}

    @PostMapping("/metas")
    @ResponseStatus(HttpStatus.CREATED)
    Progresso criar(Principal p, @Valid @RequestBody NovaMeta m) {
        return service.criarMeta(p.getName(), m.materia(), m.minutosAlvo(), m.prazo());
    }

    @PutMapping("/metas/{id}")
    Progresso editar(Principal p, @PathVariable("id") Long id, @Valid @RequestBody EdicaoMeta m) {
        return service.editarMeta(p.getName(), id, m.materia(), m.minutosAlvo(), m.prazo());
    }

    @DeleteMapping("/metas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void excluir(Principal p, @PathVariable("id") Long id) {
        service.excluirMeta(p.getName(), id);
    }

    @GetMapping("/metas")
    List<Progresso> listar(Principal p) {
        return service.listar(p.getName());
    }

    @PostMapping("/metas/{id}/sessoes")
    @ResponseStatus(HttpStatus.CREATED)
    Progresso registrar(Principal p, @PathVariable("id") Long id, @Valid @RequestBody NovaSessao s) {
        return service.registrarSessao(p.getName(), id, s.minutos(), s.data());
    }

    @GetMapping("/estatisticas")
    EstudoService.Estatisticas estatisticas(Principal p) {
        return service.estatisticas(p.getName());
    }
}
