package com.edulead.repository;

import com.edulead.model.Anexo;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnexoRepository extends JpaRepository<Anexo, Long> {
    List<Anexo> findByEmpresaIdAndInteressadoIdOrderByCriadoEmDesc(Long empresaId, Long interessadoId);

    Optional<Anexo> findByIdAndEmpresaId(Long id, Long empresaId);
}
