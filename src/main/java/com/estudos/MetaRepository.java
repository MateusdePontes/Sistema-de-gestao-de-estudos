package com.estudos;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MetaRepository extends JpaRepository<Meta, Long> {
    List<Meta> findByUsuario(String usuario);
    Optional<Meta> findByIdAndUsuario(Long id, String usuario);
}
