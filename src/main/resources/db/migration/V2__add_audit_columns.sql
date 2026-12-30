-- =============================================================================
-- V2 — Auditoria básica (criado_por / atualizado_por) em todas as tabelas
-- =============================================================================

ALTER TABLE tb_usuario
    ADD COLUMN criado_por     VARCHAR(100) NOT NULL DEFAULT 'system',
    ADD COLUMN atualizado_por VARCHAR(100) NOT NULL DEFAULT 'system';

ALTER TABLE tb_endereco
    ADD COLUMN criado_por     VARCHAR(100) NOT NULL DEFAULT 'system',
    ADD COLUMN atualizado_por VARCHAR(100) NOT NULL DEFAULT 'system';

ALTER TABLE tb_editora
    ADD COLUMN criado_por     VARCHAR(100) NOT NULL DEFAULT 'system',
    ADD COLUMN atualizado_por VARCHAR(100) NOT NULL DEFAULT 'system';

ALTER TABLE tb_quadrinista
    ADD COLUMN criado_por     VARCHAR(100) NOT NULL DEFAULT 'system',
    ADD COLUMN atualizado_por VARCHAR(100) NOT NULL DEFAULT 'system';

ALTER TABLE tb_quadrinho
    ADD COLUMN criado_por     VARCHAR(100) NOT NULL DEFAULT 'system',
    ADD COLUMN atualizado_por VARCHAR(100) NOT NULL DEFAULT 'system';

ALTER TABLE tb_colecao
    ADD COLUMN criado_por     VARCHAR(100) NOT NULL DEFAULT 'system',
    ADD COLUMN atualizado_por VARCHAR(100) NOT NULL DEFAULT 'system';

ALTER TABLE tb_produto
    ADD COLUMN criado_por     VARCHAR(100) NOT NULL DEFAULT 'system',
    ADD COLUMN atualizado_por VARCHAR(100) NOT NULL DEFAULT 'system';

ALTER TABLE tb_credito
    ADD COLUMN criado_por     VARCHAR(100) NOT NULL DEFAULT 'system',
    ADD COLUMN atualizado_por VARCHAR(100) NOT NULL DEFAULT 'system';

ALTER TABLE tb_pedido
    ADD COLUMN criado_por     VARCHAR(100) NOT NULL DEFAULT 'system',
    ADD COLUMN atualizado_por VARCHAR(100) NOT NULL DEFAULT 'system';

ALTER TABLE tb_item_pedido
    ADD COLUMN criado_por     VARCHAR(100) NOT NULL DEFAULT 'system',
    ADD COLUMN atualizado_por VARCHAR(100) NOT NULL DEFAULT 'system';
