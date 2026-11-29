package com.edulead.service;

import com.edulead.model.PerfilUsuario;
import com.edulead.repository.CursoRepository;
import com.edulead.security.AuthenticatedUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TenantIsolationServiceTest {
    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void courseFromAnotherCompanyIsNotResolvableById() {
        CursoRepository cursos = mock(CursoRepository.class);
        when(cursos.findByIdAndEmpresaId(88L, 2L)).thenReturn(java.util.Optional.empty());
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                new AuthenticatedUser(7L, PerfilUsuario.GESTOR, 2L, false), null));

        assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> new CursoService(cursos, mock(EmpresaService.class)).find(88L));

        verify(cursos).findByIdAndEmpresaId(88L, 2L);
    }
}
