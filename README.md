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
        arquivo varchar(255),
        
    CONSTRAINT fk_noticia
        FOREIGN KEY (id_noticia) REFERENCES PERFIL_ACESSO (id_noticia)
        ON DELETE RESTRICT
)

CREATE TABLE NOTICIA (
    id_noticia INT PRIMARY KEY AUTO_INCREMENT,
    titulo VARCHAR(255) NOT NULL,
    resumo VARCHAR(255) NOT NULL,
    texto TEXT NOT NULL,
    imagem_capa VARCHAR(255) NULL,
    categoria INT,
    id_autor INT,	// ver se n precisa só ligar ao id do usuário mesmo
    data_publicacao DATETIME NULL,
    situacao TINYINT NOT NULL,
    destaque BOOLEAN NOT NULL,
    CONSTRAINT fk_noticia_autor
        FOREIGN KEY (id_autor) REFERENCES USUARIO (id_usuario)
        ON DELETE RESTRICT
);

