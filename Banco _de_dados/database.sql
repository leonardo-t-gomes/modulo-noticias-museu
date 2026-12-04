CREATE DATABASE IF NOT EXISTS museu_treze_de_maio
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE museu_treze_de_maio;

CREATE TABLE IF NOT EXISTS USUARIO (
                                       id_usuario INT AUTO_INCREMENT PRIMARY KEY,
                                       nome VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    perfil_acesso INT NOT NULL,
    ativo TINYINT(1) NOT NULL DEFAULT 1,
    criado_em DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_usuario_perfil CHECK (perfil_acesso IN (1, 2, 3))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS NOTICIA (
    id_noticia INT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(255) NOT NULL,
    resumo VARCHAR(255) NOT NULL,
    texto TEXT NOT NULL,
    imagem_capa VARCHAR(255) NULL,
    categoria INT NOT NULL,
    id_usuario INT NOT NULL,
    data_publicacao DATE NOT NULL,
    situacao INT NOT NULL,
    criado_em DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em DATETIME NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_noticia_usuario
    FOREIGN KEY (id_usuario) REFERENCES USUARIO(id_usuario)
    ON DELETE RESTRICT
    ON UPDATE CASCADE,
    CONSTRAINT chk_noticia_categoria CHECK (categoria IN (1, 2, 3, 4)),
    CONSTRAINT chk_noticia_situacao CHECK (situacao IN (1, 2, 3))
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;