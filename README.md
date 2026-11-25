Projeto de bando

CREATE DATABASE museu_treze_de_maio;
USE museu_treze_de_maio;

CREATE TABLE USUARIO (
    id_usuario INT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(255) NOT NULL,
    PERFIL_ACESSO int not null,
    email VARCHAR(255) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    id_perfil INT,
    ativo BOOLEAN NOT NULL,
    CONSTRAINT fk_usuario_perfil
        FOREIGN KEY (id_perfil) REFERENCES PERFIL_ACESSO (id_perfil)
        ON DELETE RESTRICT
);

CREATE TABLE Arquivos (
        id_arquivo INT PRIMARY KEY AUTO_INCREMENT,
        id_noticia INT,
        arquivo VARCHAR(255),
        destaque INT, // colocar 0 ou 1 - 1 para capa (imagem principal), se for 0 não é imagem principal
    CONSTRAINT fk_noticia
        FOREIGN KEY (id_noticia) REFERENCES PERFIL_ACESSO (id_noticia)
        ON DELETE RESTRICT
)

CREATE TABLE NOTICIA (
    id_noticia INT PRIMARY KEY AUTO_INCREMENT,
    titulo VARCHAR(255) NOT NULL,
    resumo VARCHAR(255) NOT NULL,
    texto TEXT NOT NULL,
    categoria INT,
    id_usuario INT,	
    data_publicacao DATETIME NULL DEFAULT CURRENT_TIMESTAMP,
    situacao TINYINT NOT NULL,
    CONSTRAINT fk_noticia_usuario
        FOREIGN KEY (id_usuario) REFERENCES USUARIO (id_usuario)
        ON DELETE RESTRICT
);

