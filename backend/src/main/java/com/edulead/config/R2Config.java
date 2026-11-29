package com.edulead.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/** Registra as propriedades do Cloudflare R2 para armazenamento privado de anexos. */
@Configuration
@EnableConfigurationProperties(R2Properties.class)
public class R2Config {
}
