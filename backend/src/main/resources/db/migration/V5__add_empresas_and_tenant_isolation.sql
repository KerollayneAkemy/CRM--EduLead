-- Multiempresa: cada dado operacional passa a pertencer a uma única empresa.
-- Antes de executar em banco existente: faça backup, valide o histórico Flyway e
-- confirme que V2, V3 e V4 já representam o schema em uso.

CREATE TABLE `empresa` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `nome` varchar(255) NOT NULL,
    `plano` varchar(30) NOT NULL DEFAULT 'ESSENCIAL',
    `ativo` bit(1) NOT NULL DEFAULT b'1',
    `criado_em` datetime(6) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_empresa_nome` (`nome`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- A primeira empresa preserva e isola os registros que já existiam antes da adoção.
INSERT INTO `empresa` (`nome`, `plano`, `ativo`, `criado_em`)
VALUES ('Operação existente', 'ESSENCIAL', b'1', CURRENT_TIMESTAMP(6));
SET @empresa_inicial := LAST_INSERT_ID();

ALTER TABLE `usuario`
    ADD COLUMN `empresa_id` bigint NULL,
    ADD COLUMN `administrador_plataforma` bit(1) NOT NULL DEFAULT b'0',
    ADD KEY `idx_usuario_empresa` (`empresa_id`);

ALTER TABLE `curso`
    ADD COLUMN `empresa_id` bigint NULL,
    ADD KEY `idx_curso_empresa` (`empresa_id`);

ALTER TABLE `interessado`
    ADD COLUMN `empresa_id` bigint NULL,
    ADD KEY `idx_interessado_empresa` (`empresa_id`),
    ADD KEY `idx_interessado_empresa_responsavel` (`empresa_id`, `responsavel_id`);

ALTER TABLE `tarefa`
    ADD COLUMN `empresa_id` bigint NULL,
    ADD KEY `idx_tarefa_empresa` (`empresa_id`),
    ADD KEY `idx_tarefa_empresa_responsavel` (`empresa_id`, `responsavel_id`),
    ADD KEY `idx_tarefa_empresa_interessado` (`empresa_id`, `interessado_id`);

ALTER TABLE `interacao`
    ADD COLUMN `empresa_id` bigint NULL,
    ADD KEY `idx_interacao_empresa` (`empresa_id`),
    ADD KEY `idx_interacao_empresa_interessado` (`empresa_id`, `interessado_id`);

ALTER TABLE `anexo`
    ADD COLUMN `empresa_id` bigint NULL,
    ADD KEY `idx_anexo_empresa` (`empresa_id`),
    ADD KEY `idx_anexo_empresa_interessado` (`empresa_id`, `interessado_id`);

ALTER TABLE `historico_etapa`
    ADD COLUMN `empresa_id` bigint NULL,
    ADD KEY `idx_historico_etapa_empresa` (`empresa_id`),
    ADD KEY `idx_historico_etapa_empresa_interessado` (`empresa_id`, `interessado_id`);

UPDATE `usuario` SET `empresa_id` = @empresa_inicial WHERE `empresa_id` IS NULL;
UPDATE `curso` SET `empresa_id` = @empresa_inicial WHERE `empresa_id` IS NULL;
UPDATE `interessado` SET `empresa_id` = @empresa_inicial WHERE `empresa_id` IS NULL;
UPDATE `tarefa` SET `empresa_id` = @empresa_inicial WHERE `empresa_id` IS NULL;
UPDATE `interacao` SET `empresa_id` = @empresa_inicial WHERE `empresa_id` IS NULL;
UPDATE `anexo` SET `empresa_id` = @empresa_inicial WHERE `empresa_id` IS NULL;
UPDATE `historico_etapa` SET `empresa_id` = @empresa_inicial WHERE `empresa_id` IS NULL;

ALTER TABLE `usuario`
    MODIFY COLUMN `empresa_id` bigint NOT NULL,
    ADD CONSTRAINT `fk_usuario_empresa` FOREIGN KEY (`empresa_id`) REFERENCES `empresa` (`id`);

ALTER TABLE `curso`
    MODIFY COLUMN `empresa_id` bigint NOT NULL,
    ADD CONSTRAINT `fk_curso_empresa` FOREIGN KEY (`empresa_id`) REFERENCES `empresa` (`id`);

ALTER TABLE `interessado`
    MODIFY COLUMN `empresa_id` bigint NOT NULL,
    ADD CONSTRAINT `fk_interessado_empresa` FOREIGN KEY (`empresa_id`) REFERENCES `empresa` (`id`);

ALTER TABLE `tarefa`
    MODIFY COLUMN `empresa_id` bigint NOT NULL,
    ADD CONSTRAINT `fk_tarefa_empresa` FOREIGN KEY (`empresa_id`) REFERENCES `empresa` (`id`);

ALTER TABLE `interacao`
    MODIFY COLUMN `empresa_id` bigint NOT NULL,
    ADD CONSTRAINT `fk_interacao_empresa` FOREIGN KEY (`empresa_id`) REFERENCES `empresa` (`id`);

ALTER TABLE `anexo`
    MODIFY COLUMN `empresa_id` bigint NOT NULL,
    ADD CONSTRAINT `fk_anexo_empresa` FOREIGN KEY (`empresa_id`) REFERENCES `empresa` (`id`);

ALTER TABLE `historico_etapa`
    MODIFY COLUMN `empresa_id` bigint NOT NULL,
    ADD CONSTRAINT `fk_historico_etapa_empresa` FOREIGN KEY (`empresa_id`) REFERENCES `empresa` (`id`);
