package com.edulead.security;

import com.edulead.exception.ApiException;

/** Resolve a organização exclusivamente a partir da sessão autenticada. */
public final class TenantContext {
    private TenantContext() {
    }

    public static Long empresaId() {
        Long empresaId = CurrentUser.get().empresaId();
        if (empresaId == null) {
            throw ApiException.forbidden("A conta não está vinculada a uma empresa");
        }
        return empresaId;
    }
}
