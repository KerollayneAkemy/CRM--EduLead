package com.edulead.config;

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

/** Marca a conta da dona da plataforma por configuração de ambiente, nunca por requisição do cliente. */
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
        List<com.edulead.model.Usuario> changed = new ArrayList<>();
        if (adminEmail == null || adminEmail.isBlank()) {
            revokeAllPlatformAdmins(changed);
            saveChanges(changed);
            return;
        }

        String normalizedEmail = adminEmail.trim().toLowerCase(Locale.ROOT);
        com.edulead.model.Usuario configuredAdmin = usuarios.findByEmail(normalizedEmail).orElse(null);
        if (configuredAdmin == null) {
            revokeAllPlatformAdmins(changed);
            saveChanges(changed);
            LOGGER.warn("PLATFORM_ADMIN_EMAIL não corresponde a uma conta existente; administração de empresas desabilitada");
            return;
        }

        for (com.edulead.model.Usuario user : platformAdmins()) {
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

    private void revokeAllPlatformAdmins(List<com.edulead.model.Usuario> changed) {
        for (com.edulead.model.Usuario user : platformAdmins()) {
            user.administradorPlataforma = false;
            changed.add(user);
        }
    }

    private void saveChanges(List<com.edulead.model.Usuario> changed) {
        if (!changed.isEmpty()) {
            usuarios.saveAll(changed);
        }
    }

    private List<com.edulead.model.Usuario> platformAdmins() {
        List<com.edulead.model.Usuario> admins = usuarios.findByAdministradorPlataformaTrue();
        return admins == null ? List.of() : admins;
    }
}
