**Projeto do Banco**
````sql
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
````

**Populando Tabela**
````sql
USE museu_treze_de_maio;

-- 1. Usuários (perfil_acesso: 1 = administrador, 2 = editor, 3 = leitor)
INSERT INTO USUARIO (nome, email, senha, perfil_acesso, ativo) VALUES
('Leonardo Gomes', 'leonardo@museutrezedemaio.org.br', '123456', 1, TRUE),
('Mariana Silva', 'mariana.editora@museutrezedemaio.org.br', '123456', 2, TRUE),
('Carlos Eduardo', 'carlos.acervo@museutrezedemaio.org.br', '123456', 2, TRUE),
('Ana Paula Souza', 'ana.leitora@gmail.com', '123456', 3, TRUE),
('Roberto Mendes', 'roberto.inativo@museutrezedemaio.org.br', '123456', 2, FALSE);

-- 2. Notícias (usando id_usuario 1, 2 e 3 criados acima)
INSERT INTO NOTICIA (titulo, resumo, texto, categoria, id_usuario, data_publicacao, situacao) VALUES
(
    'Exposição celebra os 120 anos de história do Clube Treze de Maio',
    'Mostra reúne fotografias raras, atas históricas e objetos do acervo comunitário em Santa Maria.',
    'O Museu Comunitário Treze de Maio abre nesta semana uma exposição especial em homenagem à trajetória da sociedade fundada em 1903. O público poderá conferir documentos originais, registros fotográficos da comunidade negra de Santa Maria e depoimentos de antigos associados.',
    1,
    1,
    '2026-11-10 14:30:00',
    1
),
(
    'Oficina gratuita de educação patrimonial para escolas da rede pública',
    'Atividades acontecem às quintas-feiras mediante agendamento prévio pela equipe educativa.',
    'Com foco na valorização da memória local e da cultura afro-brasileira, o setor educativo do museu promove visitas mediadas e rodas de conversa voltadas a estudantes do ensino fundamental e médio de Santa Maria e região.',
    2,
    2,
    '2026-11-15 09:00:00',
    1
),
(
    'Digitalização do acervo fotográfico entra na segunda etapa',
    'Mais de 500 imagens históricas já foram catalogadas e restauradas digitalmente.',
    'A equipe de pesquisa e conservação concluiu a primeira fase de higienização e digitalização das fotografias das décadas de 1940 a 1970. O material passará a integrar o catálogo digital para consulta de pesquisadores e visitantes.',
    3,
    3,
    '2026-11-20 16:45:00',
    1
),
(
    'Programação cultural do Mês da Consciência Negra no Museu',
    'Confira os horários das apresentações musicais, debates e lançamentos de livros.',
    'Durante todo o mês de novembro, o espaço recebe artistas locais, pesquisadores e coletivos culturais para uma programação aberta à comunidade. A entrada é gratuita para todas as atividades.',
    1,
    2,
    '2026-11-22 10:15:00',
    0
);

-- 3. Arquivos (destaque: 1 = imagem principal/capa, 0 = arquivo/foto secundária)
INSERT INTO Arquivos (id_noticia, arquivo, destaque) VALUES
(1, 'uploads/noticias/exposicao_120_anos_capa.jpg', 1),
(1, 'uploads/noticias/ata_historica_1903.jpg', 0),
(2, 'uploads/noticias/oficina_educacao_patrimonial_capa.jpg', 1),
(3, 'uploads/noticias/digitalizacao_acervo_capa.jpg', 1),
(3, 'uploads/noticias/catalogo_fotografico_detalhe.jpg', 0),
(4, 'uploads/noticias/programacao_consciencia_negra_capa.jpg', 1);
````
