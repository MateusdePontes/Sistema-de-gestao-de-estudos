package com.estudos;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SessaoRepository extends JpaRepository<Sessao, Long> {
    List<Sessao> findByMetaId(Long metaId);
    List<Sessao> findByMetaUsuario(String usuario);
}
