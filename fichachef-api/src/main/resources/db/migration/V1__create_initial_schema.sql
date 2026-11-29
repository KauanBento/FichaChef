-- ============================================================================
-- FichaChef - Schema inicial do banco de dados (MySQL 8.4)
-- Versionado via Flyway | Validado pelo Hibernate (ddl-auto=validate)
-- ============================================================================

CREATE TABLE ingredientes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(120) NOT NULL,
    unidade_medida VARCHAR(10) NOT NULL,
    saldo_estoque DECIMAL(12, 3) NOT NULL DEFAULT 0.000,
    estoque_minimo DECIMAL(12, 3) NOT NULL DEFAULT 0.000,
    criado_em DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_ingredientes PRIMARY KEY (id),
    CONSTRAINT uk_ingredientes_nome UNIQUE (nome),
    CONSTRAINT chk_ingredientes_unidade_medida CHECK (unidade_medida IN ('KG', 'G', 'L', 'ML', 'UN')),
    CONSTRAINT chk_ingredientes_saldo_nao_negativo CHECK (saldo_estoque >= 0),
    CONSTRAINT chk_ingredientes_estoque_minimo_nao_negativo CHECK (estoque_minimo >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE receitas (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(150) NOT NULL,
    modo_preparo TEXT NOT NULL,
    preco_venda DECIMAL(10, 2) NOT NULL,
    criado_em DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_receitas PRIMARY KEY (id),
    CONSTRAINT uk_receitas_nome UNIQUE (nome),
    CONSTRAINT chk_receitas_preco_positivo CHECK (preco_venda > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE itens_receita (
    id BIGINT NOT NULL AUTO_INCREMENT,
    receita_id BIGINT NOT NULL,
    ingrediente_id BIGINT NOT NULL,
    quantidade DECIMAL(12, 3) NOT NULL,
    CONSTRAINT pk_itens_receita PRIMARY KEY (id),
    CONSTRAINT fk_itens_receita_receita FOREIGN KEY (receita_id)
        REFERENCES receitas (id)
        ON DELETE CASCADE,
    CONSTRAINT fk_itens_receita_ingrediente FOREIGN KEY (ingrediente_id)
        REFERENCES ingredientes (id)
        ON DELETE RESTRICT,
    CONSTRAINT uk_itens_receita_receita_ingrediente UNIQUE (receita_id, ingrediente_id),
    CONSTRAINT chk_itens_receita_quantidade_positiva CHECK (quantidade > 0),
    INDEX idx_itens_receita_ingrediente_id (ingrediente_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE movimentacoes_estoque (
    id BIGINT NOT NULL AUTO_INCREMENT,
    ingrediente_id BIGINT NOT NULL,
    receita_id BIGINT NULL,
    tipo VARCHAR(20) NOT NULL,
    quantidade DECIMAL(12, 3) NOT NULL,
    saldo_anterior DECIMAL(12, 3) NOT NULL,
    saldo_posterior DECIMAL(12, 3) NOT NULL,
    observacao VARCHAR(255) NULL,
    data_movimentacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_movimentacoes_estoque PRIMARY KEY (id),
    CONSTRAINT fk_movimentacoes_ingrediente FOREIGN KEY (ingrediente_id)
        REFERENCES ingredientes (id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_movimentacoes_receita FOREIGN KEY (receita_id)
        REFERENCES receitas (id)
        ON DELETE SET NULL,
    CONSTRAINT chk_movimentacoes_tipo CHECK (tipo IN ('ENTRADA', 'SAIDA', 'PREPARO', 'AJUSTE')),
    CONSTRAINT chk_movimentacoes_quantidade CHECK (
        (tipo = 'AJUSTE' AND quantidade <> 0) OR (tipo <> 'AJUSTE' AND quantidade > 0)
    ),
    CONSTRAINT chk_movimentacoes_saldo_anterior CHECK (saldo_anterior >= 0),
    CONSTRAINT chk_movimentacoes_saldo_posterior CHECK (saldo_posterior >= 0),
    INDEX idx_movimentacoes_ingrediente_data (ingrediente_id, data_movimentacao),
    INDEX idx_movimentacoes_receita_id (receita_id),
    INDEX idx_movimentacoes_data (data_movimentacao)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
