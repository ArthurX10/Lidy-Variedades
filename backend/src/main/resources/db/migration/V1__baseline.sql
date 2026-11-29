-- Baseline migration: schema atual inferido das entities
-- Esta migração deve ser executada apenas em bases limpas (flyway baseline)
-- Para bases existentes, use: mvn flyway:baseline -Dflyway.baselineVersion=1

CREATE TABLE IF NOT EXISTS categorias (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS marcas (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS clientes (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    telefone VARCHAR(255),
    endereco TEXT
);

CREATE TABLE IF NOT EXISTS produtos (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    descricao TEXT,
    imagem_url VARCHAR(2048),
    marca_id BIGINT REFERENCES marcas(id),
    categoria_id BIGINT REFERENCES categorias(id),
    codigo_referencia VARCHAR(255),
    preco_custo NUMERIC(19,2) NOT NULL DEFAULT 0.00,
    preco_venda NUMERIC(19,2) NOT NULL DEFAULT 0.00,
    preco_promocional NUMERIC(19,2),
    quantidade_estoque INTEGER NOT NULL DEFAULT 0,
    estoque_minimo INTEGER NOT NULL DEFAULT 0,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS vendas (
    id BIGSERIAL PRIMARY KEY,
    cliente_id BIGINT REFERENCES clientes(id),
    total_venda NUMERIC(19,2) NOT NULL DEFAULT 0.00,
    forma_pagamento VARCHAR(255),
    data_venda TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    lucro NUMERIC(19,2) NOT NULL DEFAULT 0.00
);

CREATE TABLE IF NOT EXISTS item_venda (
    id BIGSERIAL PRIMARY KEY,
    venda_id BIGINT NOT NULL REFERENCES vendas(id),
    produto_id BIGINT NOT NULL REFERENCES produtos(id),
    quantidade INTEGER NOT NULL,
    preco_unitario NUMERIC(19,2) NOT NULL,
    preco_total NUMERIC(19,2) NOT NULL,
    preco_custo NUMERIC(19,2)
);

CREATE TABLE IF NOT EXISTS store_settings (
    id BIGSERIAL PRIMARY KEY,
    whatsapp_number VARCHAR(255),
    banner_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    banner_text TEXT,
    instagram_profile VARCHAR(255),
    instagram_url VARCHAR(255)
);

-- Índices úteis
CREATE INDEX IF NOT EXISTS idx_produtos_categoria ON produtos(categoria_id);
CREATE INDEX IF NOT EXISTS idx_produtos_marca ON produtos(marca_id);
CREATE INDEX IF NOT EXISTS idx_vendas_cliente ON vendas(cliente_id);
CREATE INDEX IF NOT EXISTS idx_vendas_data ON vendas(data_venda);
CREATE INDEX IF NOT EXISTS idx_item_venda_venda ON item_venda(venda_id);
CREATE INDEX IF NOT EXISTS idx_item_venda_produto ON item_venda(produto_id);