CREATE TABLE fornecedores (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    cnpj VARCHAR(20),
    email VARCHAR(120),
    telefone VARCHAR(30),
    whatsapp VARCHAR(30) NOT NULL,
    contato VARCHAR(100),
    ativo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE produtos (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    codigo VARCHAR(40) NOT NULL UNIQUE,
    categoria VARCHAR(80),
    descricao TEXT,
    ativo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE produto_fornecedor (
    id BIGSERIAL PRIMARY KEY,
    produto_id BIGINT NOT NULL REFERENCES produtos(id),
    fornecedor_id BIGINT NOT NULL REFERENCES fornecedores(id),
    permitido BOOLEAN NOT NULL DEFAULT TRUE,
    exclusivo BOOLEAN NOT NULL DEFAULT FALSE,
    preferencial BOOLEAN NOT NULL DEFAULT FALSE,
    observacao TEXT,
    CONSTRAINT uk_produto_fornecedor UNIQUE (produto_id, fornecedor_id)
);

CREATE TABLE pedidos (
    id BIGSERIAL PRIMARY KEY,
    fornecedor_id BIGINT NOT NULL REFERENCES fornecedores(id),
    status VARCHAR(40) NOT NULL,
    data_criacao TIMESTAMP NOT NULL,
    data_atualizacao TIMESTAMP
);

CREATE TABLE itens_pedido (
    id BIGSERIAL PRIMARY KEY,
    pedido_id BIGINT NOT NULL REFERENCES pedidos(id) ON DELETE CASCADE,
    produto_id BIGINT NOT NULL REFERENCES produtos(id),
    quantidade INTEGER NOT NULL CHECK (quantidade > 0),
    observacao TEXT
);

CREATE TABLE mensagens_pedido (
    id BIGSERIAL PRIMARY KEY,
    pedido_id BIGINT NOT NULL REFERENCES pedidos(id),
    fornecedor_id BIGINT NOT NULL REFERENCES fornecedores(id),
    canal VARCHAR(30) NOT NULL,
    telefone_destino VARCHAR(30) NOT NULL,
    mensagem TEXT NOT NULL,
    link_whatsapp TEXT NOT NULL,
    status VARCHAR(40) NOT NULL,
    data_criacao TIMESTAMP NOT NULL,
    data_abertura TIMESTAMP
);

CREATE TABLE templates_mensagem (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    canal VARCHAR(30) NOT NULL,
    conteudo TEXT NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE
);
