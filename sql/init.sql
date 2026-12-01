-- Script Inicial do Banco de Dados MySQL
CREATE DATABASE IF NOT EXISTS db_filmes
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE db_filmes;

-- A tabela 'filme' também é gerada/atualizada automaticamente pelo Hibernate (ddl-auto=update),
-- mas pode ser criada manualmente com a estrutura abaixo:
CREATE TABLE IF NOT EXISTS filme (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(150) NOT NULL,
    produtor VARCHAR(150) NOT NULL,
    duracao FLOAT NOT NULL,
    midia VARCHAR(30) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
