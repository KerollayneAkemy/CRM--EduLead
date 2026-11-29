package com.edulead.security;

import com.edulead.model.PerfilUsuario;

/** Dados mínimos carregados da conta autenticada para aplicar regras de acesso no backend. */
public record AuthenticatedUser(Long id, PerfilUsuario perfil, Long empresaId, boolean administradorPlataforma) {
    /** Mantém os testes e integrações legadas usando a empresa de demonstração padrão. */
    public AuthenticatedUser(Long id, PerfilUsuario perfil) {
        this(id, perfil, 1L, false);
    }

    public boolean isGestor() {
        return perfil == PerfilUsuario.GESTOR;
    }

    public boolean isPlatformAdmin() {
        return administradorPlataforma;
    }
}
