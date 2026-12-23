package com.estudos;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EstudoService {
    private final MetaRepository metas;
    private final SessaoRepository sessoes;

    public EstudoService(MetaRepository metas, SessaoRepository sessoes) {
        this.metas = metas;
        this.sessoes = sessoes;
    }

    public Progresso criarMeta(String usuario, String materia, int minutosAlvo, LocalDate prazo) {
        Meta meta = new Meta(materia, minutosAlvo, prazo);
        meta.definirDono(usuario);
        return progresso(metas.save(meta));
    }

    public Progresso editarMeta(String usuario, Long id, String materia, int minutosAlvo, LocalDate prazo) {
        Meta meta = buscar(usuario, id);
        meta.atualizar(materia, minutosAlvo, prazo);
        return progresso(metas.save(meta));
    }

    @Transactional
    public void excluirMeta(String usuario, Long id) {
        Meta meta = buscar(usuario, id);
        sessoes.deleteAll(sessoes.findByMetaId(id));
        metas.delete(meta);
    }

    public Progresso registrarSessao(String usuario, Long id, int minutos, LocalDate data) {
        Meta meta = buscar(usuario, id);
        sessoes.save(new Sessao(meta, minutos, data != null ? data : LocalDate.now()));
        return progresso(meta);
    }

    public List<Progresso> listar(String usuario) {
        return metas.findByUsuario(usuario).stream().map(this::progresso).toList();
    }

    private Meta buscar(String usuario, Long id) {
        return metas.findByIdAndUsuario(id, usuario).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Meta não encontrada"));
    }

    public Estatisticas estatisticas(String usuario) {
        List<Sessao> todas = sessoes.findByMetaUsuario(usuario);
        LocalDate hoje = LocalDate.now();
        int total = todas.stream().mapToInt(Sessao::getMinutos).sum();
        int semana = todas.stream()
                .filter(s -> s.getData().isAfter(hoje.minusDays(7)) && !s.getData().isAfter(hoje))
                .mapToInt(Sessao::getMinutos).sum();
        Map<String, Integer> porMateria = todas.stream().collect(Collectors.groupingBy(
                s -> s.getMeta().getMateria(), TreeMap::new,
                Collectors.summingInt(Sessao::getMinutos)));
        long concluidas = listar(usuario).stream()
                .filter(p -> p.situacao().equals("CONCLUIDA")).count();
        return new Estatisticas(total, semana, concluidas, porMateria);
    }

    private Progresso progresso(Meta meta) {
        int feitos = sessoes.findByMetaId(meta.getId()).stream()
                .mapToInt(Sessao::getMinutos).sum();
        return Progresso.calcular(meta, feitos, LocalDate.now());
    }

    public record Estatisticas(int minutosTotais, int minutosUltimos7Dias,
                               long metasConcluidas, Map<String, Integer> minutosPorMateria) {}
}
