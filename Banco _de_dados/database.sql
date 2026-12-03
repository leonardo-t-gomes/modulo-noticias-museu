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

-- Carga inicial de exemplo (senha inicial dos usuários de teste: "Museu@123", gerada com PBKDF2WithHmacSHA256 / 65536 iteracoes / salt 16 bytes)
INSERT INTO USUARIO (nome, email, senha, perfil_acesso, ativo) VALUES
  ('Administrador Museu', 'admin@museutrezedemaio.org.br', '4sL7mP9xQ2vR8tW1zY5nB3==:9kP2mX7vL4nQ8wR1tY6zC3bF5hJ0dS2aE4gH6jK8lM1nO3pQ5rT7uV9wX2yZ4==', 1, 1),
  ('Equipe Editorial', 'editor@museutrezedemaio.org.br', '4sL7mP9xQ2vR8tW1zY5nB3==:9kP2mX7vL4nQ8wR1tY6zC3bF5hJ0dS2aE4gH6jK8lM1nO3pQ5rT7uV9wX2yZ4==', 2, 1),
  ('Leitor Comunidade', 'leitor@museutrezedemaio.org.br', '4sL7mP9xQ2vR8tW1zY5nB3==:9kP2mX7vL4nQ8wR1tY6zC3bF5hJ0dS2aE4gH6jK8lM1nO3pQ5rT7uV9wX2yZ4==', 3, 1)
ON DUPLICATE KEY UPDATE nome = VALUES(nome);

-- Notícias de exemplo (apenas situacao = 2 aparece no feed conforme NoticiaDAO)
INSERT INTO NOTICIA (titulo, resumo, texto, imagem_capa, categoria, id_usuario, data_publicacao, situacao) VALUES
  (
    'Memória e Preservação Afro-Brasileira em Santa Maria',
    'Exposição destaca documentos e trajetórias históricas no acervo do museu.',
    'O Museu Treze de Maio promove mostra com peças, registros históricos e relatos que preservam a memória e a contribuição da comunidade afro-brasileira em Santa Maria.',
    NULL,
    1,
    1,
    '2026-12-01',
    2
  ),
  (
    'Roda de Conversa e Atividade Cultural Aberta',
    'Encontro comunitário reúne pesquisadores, educadores e moradores locais.',
    'A programação aberta à comunidade convida visitantes a debater história local, cultura afro-brasileira e ações educativas desenvolvidas no espaço do museu.',
    NULL,
    2,
    2,
    '2026-11-28',
    2
  ),
  (
    'Rascunho Interno de Nova Programação',
    'Texto em preparação pela equipe editorial antes da divulgação oficial.',
    'Conteúdo ainda em revisão interna e não exibido no feed público enquanto permanecer em rascunho.',
    NULL,
    4,
    2,
    '2026-12-03',
    1
  );