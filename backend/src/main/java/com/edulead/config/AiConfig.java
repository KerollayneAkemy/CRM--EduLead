package com.edulead.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Registra as propriedades da integração de IA sem expor credenciais em código
 * ou no frontend.
 */
@Configuration
@EnableConfigurationProperties(AiProperties.class)
public class AiConfig {
}
