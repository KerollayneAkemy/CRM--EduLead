package com.edulead.repository;

import com.edulead.model.Interessado;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InteressadoRepository extends JpaRepository<Interessado, Long> {

    List<Interessado> findByEmpresaIdOrderByNomeAsc(Long empresaId);

    List<Interessado> findByEmpresaIdAndResponsavelId(Long empresaId, Long responsavelId);

    Optional<Interessado> findByIdAndEmpresaId(Long id, Long empresaId);
}

