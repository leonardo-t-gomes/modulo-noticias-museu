CREATE DATABASE IF NOT EXISTS museu_treze_de_maio;
USE museu_treze_de_maio;

CREATE TABLE USUARIO (
    id_usuario INT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    perfil_acesso INT NOT NULL, -- 1 = administrador, 2 = editor, 3 = leitor
    ativo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE NOTICIA (
    id_noticia INT PRIMARY KEY AUTO_INCREMENT,
    titulo VARCHAR(255) NOT NULL,
    resumo VARCHAR(255) NOT NULL,
    texto TEXT NOT NULL,
    categoria INT,
    id_usuario INT NOT NULL,
    data_publicacao DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
    situacao TINYINT NOT NULL,
    CONSTRAINT fk_noticia_usuario
        FOREIGN KEY (id_usuario) REFERENCES USUARIO (id_usuario)
        ON DELETE RESTRICT
);

CREATE TABLE Arquivos (
    id_arquivo INT PRIMARY KEY AUTO_INCREMENT,
    id_noticia INT NOT NULL,
    arquivo VARCHAR(255),
    destaque INT DEFAULT 0, -- 0 ou 1: 1 para capa (imagem principal), 0 se não for imagem principal
    CONSTRAINT fk_arquivo_noticia
        FOREIGN KEY (id_noticia) REFERENCES NOTICIA (id_noticia)
        ON DELETE RESTRICT
);
