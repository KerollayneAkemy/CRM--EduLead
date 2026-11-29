package com.edulead.service;

import com.edulead.exception.ApiException;
import com.edulead.model.EtapaFunil;
import com.edulead.model.Interessado;
import com.edulead.repository.InteracaoRepository;
import com.edulead.repository.InteressadoRepository;
import com.edulead.repository.TarefaRepository;
import com.edulead.security.AuthenticatedUser;
import com.edulead.security.CurrentUser;
import com.edulead.security.TenantContext;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Mantém interessados e suas relações dentro da empresa da sessão, aplicando a
 * visão restrita do atendente sobre registros sob sua responsabilidade.
 */
@Service
public class InteressadoService {

    private final InteressadoRepository interessados;
    private final CursoService cursos;
    private final UsuarioService usuarios;
    private final InteracaoRepository interacoes;
    private final TarefaRepository tarefas;
    private final EmpresaService empresas;

    public InteressadoService(InteressadoRepository interessados, CursoService cursos, UsuarioService usuarios,
            InteracaoRepository interacoes, TarefaRepository tarefas, EmpresaService empresas) {
        this.interessados = interessados;
        this.cursos = cursos;
        this.usuarios = usuarios;
        this.interacoes = interacoes;
        this.tarefas = tarefas;
        this.empresas = empresas;
    }

    public List<Interessado> all() {
        AuthenticatedUser current = CurrentUser.get();
        Long empresaId = TenantContext.empresaId();
        return current.isGestor()
                ? interessados.findByEmpresaIdOrderByNomeAsc(empresaId)
                : interessados.findByEmpresaIdAndResponsavelId(empresaId, current.id());
    }

    public Interessado find(Long id) {
        Interessado interessado = interessados.findByIdAndEmpresaId(id, TenantContext.empresaId())
                .orElseThrow(() -> ApiException.notFound("Interessado"));
        ensureAccess(interessado);
        return interessado;
    }

    public List<Interessado> followUps() {
        LocalDate limit = LocalDate.now().plusDays(7);
        return all().stream()
                .filter(item -> item.proximoContato != null && item.proximoContato.compareTo(limit) <= 0)
                .filter(item -> !EtapaFunil.MATRICULA_REALIZADA.name().equals(item.etapa))
                .filter(item -> !EtapaFunil.DESISTIU.name().equals(item.etapa))
                .sorted(Comparator.comparing(item -> item.proximoContato))
                .toList();
    }

    public Interessado create(Interessado incoming) {
        validate(incoming);
        if (incoming.etapa == null || incoming.etapa.isBlank()) {
            incoming.etapa = EtapaFunil.NOVO_INTERESSADO.name();
        }

        AuthenticatedUser current = CurrentUser.get();
        // Um atendente não escolhe outro responsável: o backend usa o usuário do JWT.
        if (!current.isGestor()) {
            incoming.responsavel = usuarios.find(current.id());
        }
        incoming.empresa = empresas.currentEmpresa();
        resolveRelations(incoming);
        return interessados.save(incoming);
    }

    public Interessado update(Long id, Interessado incoming) {
        Interessado current = find(id);
        validate(incoming);

        // Atendentes podem editar o lead, mas não podem transferi-lo para outro usuário.
        if (!CurrentUser.get().isGestor()) {
            incoming.responsavel = current.responsavel;
        }
        resolveRelations(incoming);
        incoming.id = current.id;
        incoming.empresa = current.empresa;
        return interessados.save(incoming);
    }

    public Interessado changeStage(Long id, String etapa) {
        String etapaValidada = stage(etapa);
        Interessado item = find(id);
        // A validação usa o enum para manter o funil igual no front-end e no back-end.
        item.etapa = etapaValidada;
        // Registrar a movimentação também atualiza a referência do último contato.
        item.ultimoContato = LocalDate.now();
        return interessados.save(item);
    }

    public void delete(Long id) {
        requireGestor();
        Interessado interessado = find(id);
        // Preserva histórico de atendimento e evita exclusões acidentais de dados relacionados.
        Long empresaId = TenantContext.empresaId();
        if (interacoes.existsByEmpresaIdAndInteressadoId(empresaId, id)
                || tarefas.existsByEmpresaIdAndInteressadoId(empresaId, id)) {
            throw ApiException.badRequest("Não é possível excluir este interessado pois há histórico ou tarefas vinculadas a ele.");
        }
        interessados.delete(interessado);
    }

    private void validate(Interessado item) {
        if (item.nome == null || item.nome.isBlank() || item.telefone == null || item.telefone.isBlank()) {
            throw ApiException.badRequest("Nome e telefone são obrigatórios");
        }
        if (item.email != null && !item.email.isBlank() && !item.email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw ApiException.badRequest("E-mail inválido");
        }
        if (item.etapa != null && !item.etapa.isBlank()) {
            item.etapa = stage(item.etapa);
        }
    }

    private String stage(String value) {
        try {
            return EtapaFunil.valueOf(value).name();
        } catch (IllegalArgumentException | NullPointerException e) {
            throw ApiException.badRequest("Etapa inválida");
        }
    }

    private void resolveRelations(Interessado item) {
        if (item.curso != null) {
            if (item.curso.id == null) {
                throw ApiException.badRequest("Curso inválido");
            }
            item.curso = cursos.find(item.curso.id);
        }

        if (item.responsavel != null) {
            if (item.responsavel.id == null) {
                throw ApiException.badRequest("Responsável inválido");
            }
            item.responsavel = usuarios.find(item.responsavel.id);
        }
    }

    private void ensureAccess(Interessado interessado) {
        AuthenticatedUser current = CurrentUser.get();
        if (!current.isGestor()
                && (interessado.responsavel == null || !current.id().equals(interessado.responsavel.id))) {
            throw ApiException.forbidden("Você não possui acesso a este interessado");
        }
    }

    private void requireGestor() {
        if (!CurrentUser.get().isGestor()) {
            throw ApiException.forbidden("Apenas gestores podem excluir interessados");
        }
    }
}
