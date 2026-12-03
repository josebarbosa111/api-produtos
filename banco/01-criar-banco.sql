-- Execute com uma conta autorizada no MySQL local ou no Azure.
CREATE DATABASE IF NOT EXISTS loja CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE loja;

-- Opcional: o Hibernate tambem cria esta tabela na inicializacao.
CREATE TABLE IF NOT EXISTS produtos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    preco DECIMAL(12,2) NOT NULL CHECK (preco >= 0),
    quantidade INT NOT NULL CHECK (quantidade >= 0)
);

-- Consulta para confirmar os cadastros:
SELECT * FROM produtos ORDER BY id DESC;
