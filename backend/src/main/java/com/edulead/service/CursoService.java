package com.edulead.service;

import com.edulead.exception.ApiException;
import com.edulead.model.Curso;
import com.edulead.repository.CursoRepository;
import com.edulead.security.CurrentUser;
import com.edulead.security.TenantContext;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

/** Regras de manutenção de cursos sempre limitadas à empresa autenticada. */
@Service
public class CursoService {
    private final CursoRepository cursos;
    private final EmpresaService empresas;

    public CursoService(CursoRepository cursos, EmpresaService empresas) {
        this.cursos = cursos;
        this.empresas = empresas;
    }

    public List<Curso> all() {
        return cursos.findByEmpresaIdOrderByNomeAsc(TenantContext.empresaId());
    }

    public Curso create(Curso curso) {
        requireGestor();
        validate(curso);
        curso.empresa = empresas.currentEmpresa();
        return cursos.save(curso);
    }

    public Curso update(Long id, Curso incoming) {
        requireGestor();
        Curso current = find(id);
        validate(incoming);
        current.nome = incoming.nome.trim();
        current.descricao = incoming.descricao;
        current.ativo = incoming.ativo;
        return cursos.save(current);
    }

    public void delete(Long id) {
        requireGestor();
        try {
            cursos.delete(find(id));
            cursos.flush();
        } catch (DataIntegrityViolationException e) {
            throw ApiException.badRequest("Não é possível excluir este curso pois existem interessados vinculados a ele. Recomendamos arquivá-lo.");
        }
    }

    public Curso find(Long id) {
        return cursos.findByIdAndEmpresaId(id, TenantContext.empresaId())
                .orElseThrow(() -> ApiException.notFound("Curso"));
    }

    private void validate(Curso curso) {
        if (curso.nome == null || curso.nome.isBlank()) {
            throw ApiException.badRequest("Informe o nome do curso");
        }
    }

    private void requireGestor() {
        if (!CurrentUser.get().isGestor()) {
            throw ApiException.forbidden("Apenas gestores podem administrar cursos");
        }
    }
}
