package com.edulead.config;

import com.edulead.model.Usuario;
import com.edulead.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PlatformAdminBootstrapTest {
    @Test
    void keepsPlatformAccessOnlyForTheConfiguredExistingAccount() {
        UsuarioRepository usuarios = mock(UsuarioRepository.class);
        Usuario formerAdmin = user(1L, true);
        Usuario owner = user(2L, false);
        when(usuarios.findByEmail("dona@edulead.com")).thenReturn(Optional.of(owner));
        when(usuarios.findByAdministradorPlataformaTrue()).thenReturn(List.of(formerAdmin));

        new PlatformAdminBootstrap(usuarios, "DONA@EDULEAD.COM").assignConfiguredAdmin();

        assertFalse(formerAdmin.administradorPlataforma);
        assertTrue(owner.administradorPlataforma);
        verify(usuarios).saveAll(any());
    }

    @Test
    void removesPlatformAccessWhenNoOwnerEmailIsConfigured() {
        UsuarioRepository usuarios = mock(UsuarioRepository.class);
        Usuario formerAdmin = user(1L, true);
        when(usuarios.findByAdministradorPlataformaTrue()).thenReturn(List.of(formerAdmin));

        new PlatformAdminBootstrap(usuarios, " ").assignConfiguredAdmin();

        assertFalse(formerAdmin.administradorPlataforma);
        verify(usuarios).saveAll(any());
    }

    private Usuario user(Long id, boolean platformAdmin) {
        Usuario user = new Usuario();
        user.id = id;
        user.administradorPlataforma = platformAdmin;
        return user;
    }
}
