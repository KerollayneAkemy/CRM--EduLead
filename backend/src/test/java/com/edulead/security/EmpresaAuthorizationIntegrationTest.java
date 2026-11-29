package com.edulead.security;

import com.edulead.controller.EmpresaController;
import com.edulead.model.Empresa;
import com.edulead.model.Usuario;
import com.edulead.repository.UsuarioRepository;
import com.edulead.service.EmpresaService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmpresaController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, JwtService.class})
@TestPropertySource(properties = {
        "edulead.jwt.secret=segredo-de-teste-com-pelo-menos-trinta-e-dois-caracteres",
        "edulead.cors.allowed-origin=http://localhost:5173"
})
class EmpresaAuthorizationIntegrationTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private JwtService jwt;

    @MockitoBean
    private EmpresaService empresas;

    @MockitoBean
    private UsuarioRepository usuarios;

    @BeforeEach
    void configureUsers() {
        when(usuarios.findById(eq(1L))).thenReturn(Optional.of(user(1L, false)));
        when(usuarios.findById(eq(2L))).thenReturn(Optional.of(user(2L, true)));
        when(empresas.all()).thenReturn(List.of());
    }

    @Test
    void companyEndpointsRejectUnauthenticatedAndNonPlatformAdminRequests() throws Exception {
        mvc.perform(get("/api/empresas")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/empresas").header("Authorization", "Bearer " + jwt.generateToken(1L, "GESTOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void platformAdminCanListCompanies() throws Exception {
        mvc.perform(get("/api/empresas").header("Authorization", "Bearer " + jwt.generateToken(2L, "GESTOR")))
                .andExpect(status().isOk());
    }

    private Usuario user(Long id, boolean platformAdmin) {
        Empresa empresa = new Empresa();
        empresa.id = 1L;
        empresa.ativo = true;
        Usuario user = new Usuario();
        user.id = id;
        user.cargo = "GESTOR";
        user.ativo = true;
        user.administradorPlataforma = platformAdmin;
        user.empresa = empresa;
        return user;
    }
}
