package com.edulead.repository;

import com.edulead.model.Curso;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CursoRepository extends JpaRepository<Curso, Long> {
    List<Curso> findByEmpresaIdOrderByNomeAsc(Long empresaId);

    Optional<Curso> findByIdAndEmpresaId(Long id, Long empresaId);
}

