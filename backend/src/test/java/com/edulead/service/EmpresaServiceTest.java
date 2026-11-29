package com.edulead.service;

import com.edulead.dto.EmpresaCadastroRequest;
import com.edulead.model.Empresa;
import com.edulead.model.PerfilUsuario;
import com.edulead.model.PlanoEmpresa;
import com.edulead.model.Usuario;
import com.edulead.repository.EmpresaRepository;
import com.edulead.repository.UsuarioRepository;
import com.edulead.security.AuthenticatedUser;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EmpresaServiceTest {
    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void platformAdminCreatesCompanyAndItsInitialManager() {
        EmpresaRepository empresas = mock(EmpresaRepository.class);
        UsuarioRepository usuarios = mock(UsuarioRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        when(empresas.findByNomeIgnoreCase("Escola Horizonte")).thenReturn(Optional.empty());
        when(usuarios.findByEmail("gestor@horizonte.com")).thenReturn(Optional.empty());
        when(empresas.save(any(Empresa.class))).thenAnswer(invocation -> {
            Empresa company = invocation.getArgument(0);
            company.id = 9L;
            return company;
        });
        when(encoder.encode("senha-segura")).thenReturn("bcrypt");
        authenticatePlatformAdmin();

        Empresa created = new EmpresaService(empresas, usuarios, encoder).create(new EmpresaCadastroRequest(
                "Escola Horizonte", "PROFISSIONAL", "Marina Gestora", "GESTOR@HORIZONTE.COM", "senha-segura"));

        assertEquals(9L, created.id);
        assertEquals(PlanoEmpresa.PROFISSIONAL, created.plano);
        org.mockito.ArgumentCaptor<Usuario> manager = org.mockito.ArgumentCaptor.forClass(Usuario.class);
        verify(usuarios).save(manager.capture());
        assertEquals("GESTOR", manager.getValue().cargo);
        assertEquals("gestor@horizonte.com", manager.getValue().email);
        assertEquals(created, manager.getValue().empresa);
    }

    @Test
    void rejectsAnEmailAlreadyUsedByAnotherCompany() {
        EmpresaRepository empresas = mock(EmpresaRepository.class);
        UsuarioRepository usuarios = mock(UsuarioRepository.class);
        when(empresas.findByNomeIgnoreCase("Nova Escola")).thenReturn(Optional.empty());
        when(usuarios.findByEmail("existente@escola.com")).thenReturn(Optional.of(new Usuario()));
        authenticatePlatformAdmin();

        assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> new EmpresaService(empresas, usuarios, mock(PasswordEncoder.class)).create(new EmpresaCadastroRequest(
                        "Nova Escola", "ESSENCIAL", "Nova Gestora", "existente@escola.com", "senha-segura")));
    }

    @Test
    void companyManagerCannotAdministerPlatformCompanies() {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                new AuthenticatedUser(2L, PerfilUsuario.GESTOR, 1L, false), null));

        assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> new EmpresaService(mock(EmpresaRepository.class), mock(UsuarioRepository.class),
                        mock(PasswordEncoder.class)).all());
    }

    private void authenticatePlatformAdmin() {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                new AuthenticatedUser(1L, PerfilUsuario.GESTOR, 1L, true), null));
    }
}
