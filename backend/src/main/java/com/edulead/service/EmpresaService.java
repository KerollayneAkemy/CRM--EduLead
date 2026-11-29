package com.edulead.service;

import com.edulead.dto.EmpresaAtualizacaoRequest;
import com.edulead.dto.EmpresaCadastroRequest;
import com.edulead.exception.ApiException;
import com.edulead.model.Empresa;
import com.edulead.model.PerfilUsuario;
import com.edulead.model.PlanoEmpresa;
import com.edulead.model.Usuario;
import com.edulead.repository.EmpresaRepository;
import com.edulead.repository.UsuarioRepository;
import com.edulead.security.CurrentUser;
import com.edulead.security.TenantContext;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmpresaService {
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_PASSWORD_BYTES = 72;

    private final EmpresaRepository empresas;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;

    public EmpresaService(EmpresaRepository empresas, UsuarioRepository usuarios, PasswordEncoder passwordEncoder) {
        this.empresas = empresas;
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Empresa> all() {
        requirePlatformAdmin();
        return empresas.findAll(Sort.by(Sort.Direction.ASC, "nome"));
    }

    /** Empresa do usuário atual; nunca é recebida pela requisição do cliente. */
    public Empresa currentEmpresa() {
        Long empresaId = TenantContext.empresaId();
        return empresas.findById(empresaId)
                .filter(empresa -> empresa.ativo)
                .orElseThrow(() -> ApiException.forbidden("A empresa desta conta está inativa"));
    }

    /**
     * Cria a empresa e seu primeiro gestor em uma única transação para impedir
     * organizações sem conta administrativa inicial.
     */
    @Transactional
    public Empresa create(EmpresaCadastroRequest request) {
        requirePlatformAdmin();
        if (request == null) {
            throw ApiException.badRequest("Informe os dados da empresa");
        }
        String nome = required(request.nome(), "Informe o nome da empresa");
        if (empresas.findByNomeIgnoreCase(nome).isPresent()) {
            throw ApiException.badRequest("Já existe uma empresa com este nome");
        }

        String nomeGestor = required(request.nomeGestor(), "Informe o nome do gestor inicial");
        String emailGestor = email(request.emailGestor());
        String senhaGestor = required(request.senhaGestor(), "Informe a senha do gestor inicial");
        validatePassword(senhaGestor);
        if (usuarios.findByEmail(emailGestor).isPresent()) {
            throw ApiException.badRequest("Já existe usuário com este e-mail");
        }

        Empresa empresa = new Empresa();
        empresa.nome = nome;
        empresa.plano = plan(request.plano());
        empresa = empresas.save(empresa);

        Usuario gestor = new Usuario();
        gestor.nome = nomeGestor;
        gestor.email = emailGestor;
        gestor.senha = passwordEncoder.encode(senhaGestor);
        gestor.cargo = PerfilUsuario.GESTOR.name();
        gestor.empresa = empresa;
        usuarios.save(gestor);
        return empresa;
    }

    /** Atualiza somente atributos administrativos e impede desativar a própria empresa. */
    public Empresa update(Long id, EmpresaAtualizacaoRequest request) {
        requirePlatformAdmin();
        Empresa empresa = empresas.findById(id).orElseThrow(() -> ApiException.notFound("Empresa"));
        if (request == null) {
            throw ApiException.badRequest("Informe os dados da empresa");
        }
        if (request.nome() != null) {
            String nome = required(request.nome(), "Informe o nome da empresa");
            empresas.findByNomeIgnoreCase(nome)
                    .filter(other -> !other.id.equals(empresa.id))
                    .ifPresent(other -> {
                        throw ApiException.badRequest("Já existe uma empresa com este nome");
                    });
            empresa.nome = nome;
        }
        if (request.plano() != null) {
            empresa.plano = plan(request.plano());
        }
        if (request.ativo() != null) {
            if (!request.ativo() && empresa.id.equals(CurrentUser.get().empresaId())) {
                throw ApiException.badRequest("Não é possível desativar a empresa da conta administrativa atual");
            }
            empresa.ativo = request.ativo();
        }
        return empresas.save(empresa);
    }

    private void requirePlatformAdmin() {
        if (!CurrentUser.get().isPlatformAdmin()) {
            throw ApiException.forbidden("Apenas a administração da plataforma pode gerenciar empresas");
        }
    }

    private String required(String value, String message) {
        if (value == null || value.isBlank()) {
            throw ApiException.badRequest(message);
        }
        return value.trim();
    }

    private String email(String value) {
        String email = required(value, "Informe o e-mail do gestor inicial").toLowerCase(Locale.ROOT);
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw ApiException.badRequest("E-mail inválido");
        }
        return email;
    }

    private PlanoEmpresa plan(String value) {
        try {
            return PlanoEmpresa.from(value);
        } catch (IllegalArgumentException exception) {
            throw ApiException.badRequest("Plano inválido. Use ESSENCIAL ou PROFISSIONAL");
        }
    }

    private void validatePassword(String password) {
        if (password.length() < MIN_PASSWORD_LENGTH
                || password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw ApiException.badRequest("A senha deve possuir ao menos 8 caracteres e no máximo 72 bytes");
        }
    }
}
