package com.edulead.config;

import com.edulead.model.Usuario;
import com.edulead.repository.UsuarioRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Sincroniza a permissão administrativa da plataforma a partir da variável de
 * ambiente. A permissão nunca é recebida do navegador nem escolhida no cadastro
 * comum de usuários.
 */
@Component
public class PlatformAdminBootstrap {
    private static final Logger LOGGER = LoggerFactory.getLogger(PlatformAdminBootstrap.class);

    private final UsuarioRepository usuarios;
    private final String adminEmail;

    public PlatformAdminBootstrap(UsuarioRepository usuarios,
            @Value("${edulead.platform.admin-email:}") String adminEmail) {
        this.usuarios = usuarios;
        this.adminEmail = adminEmail;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void assignConfiguredAdmin() {
        List<Usuario> changed = new ArrayList<>();
        if (adminEmail == null || adminEmail.isBlank()) {
            revokeAllPlatformAdmins(changed);
            saveChanges(changed);
            return;
        }

        String normalizedEmail = adminEmail.trim().toLowerCase(Locale.ROOT);
        Usuario configuredAdmin = usuarios.findByEmail(normalizedEmail).orElse(null);
        if (configuredAdmin == null) {
            revokeAllPlatformAdmins(changed);
            saveChanges(changed);
            LOGGER.warn("PLATFORM_ADMIN_EMAIL não corresponde a uma conta existente; administração de empresas desabilitada");
            return;
        }

        for (Usuario user : platformAdmins()) {
            if (!user.id.equals(configuredAdmin.id)) {
                user.administradorPlataforma = false;
                changed.add(user);
            }
        }
        if (!configuredAdmin.administradorPlataforma) {
            configuredAdmin.administradorPlataforma = true;
            changed.add(configuredAdmin);
        }
        saveChanges(changed);
    }

    /** Remove a permissão quando não há uma conta válida configurada no ambiente. */
    private void revokeAllPlatformAdmins(List<Usuario> changed) {
        for (Usuario user : platformAdmins()) {
            user.administradorPlataforma = false;
            changed.add(user);
        }
    }

    private void saveChanges(List<Usuario> changed) {
        if (!changed.isEmpty()) {
            usuarios.saveAll(changed);
        }
    }

    private List<Usuario> platformAdmins() {
        List<Usuario> admins = usuarios.findByAdministradorPlataformaTrue();
        return admins == null ? List.of() : admins;
    }
}
