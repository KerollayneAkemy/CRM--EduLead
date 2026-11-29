package com.edulead.repository;

import com.edulead.model.Tarefa;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TarefaRepository extends JpaRepository<Tarefa, Long> {

    List<Tarefa> findByEmpresaIdOrderByPrazoAsc(Long empresaId);

    List<Tarefa> findByEmpresaIdAndResponsavelIdOrderByPrazoAsc(Long empresaId, Long responsavelId);

    List<Tarefa> findByEmpresaIdAndInteressadoIdOrderByPrazoAsc(Long empresaId, Long interessadoId);

    List<Tarefa> findByEmpresaIdAndInteressadoIdAndResponsavelIdOrderByPrazoAsc(Long empresaId, Long interessadoId,
            Long responsavelId);

    Optional<Tarefa> findByIdAndEmpresaId(Long id, Long empresaId);

    boolean existsByEmpresaIdAndInteressadoId(Long empresaId, Long interessadoId);
}
