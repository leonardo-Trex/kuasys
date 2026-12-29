-- =============================================================================
-- V2 — Seed limpo exclusivo do perfil %dev (nunca executado em %prod)
-- Todos os CPFs, CNPJs, CEPs, ISBNs e associações respeitam as regras da API.
-- =============================================================================

-- -----------------------------------------------------------------------------
-- Quadrinistas
-- -----------------------------------------------------------------------------
INSERT INTO tb_quadrinista (data_cadastro, data_atualizacao, version, nome, nacionalidade, data_nascimento)
VALUES (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Alan Moore', 'Britânico', DATE '1953-11-18'),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Dave Gibbons', 'Britânico', DATE '1949-04-14'),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Neil Gaiman', 'Britânico', DATE '1960-11-10'),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Katsuhiro Otomo', 'Japonês', DATE '1954-04-14'),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Jean Giraud (Moebius)', 'Francês', DATE '1938-05-08'),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Alejandro Jodorowsky', 'Chileno', DATE '1929-02-17'),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Mauricio de Sousa', 'Brasileiro', DATE '1935-10-27'),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Art Spiegelman', 'Estadunidense', DATE '1948-02-15');

-- -----------------------------------------------------------------------------
-- Editoras (CNPJs válidos)
-- -----------------------------------------------------------------------------
INSERT INTO tb_editora (data_cadastro, data_atualizacao, version, nome, cnpj)
VALUES (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Panini Comics', '11.222.333/0001-81'),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Pipoca & Nanquim', '33.000.167/0001-01'),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Editora JBC', '06.990.590/0001-23');

-- -----------------------------------------------------------------------------
-- Quadrinhos (codigo_genero: 1=ACAO, 2=AVENTURA, 3=FICCAO_CIENTIFICA, 4=FANTASIA, 5=TERROR)
-- -----------------------------------------------------------------------------
INSERT INTO tb_quadrinho (data_cadastro, data_atualizacao, version, titulo, sinopse, codigo_genero)
VALUES (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Watchmen', 'Em uma realidade alternativa dos anos 1980, ex-vigilantes investigam uma conspiração global.', 1),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Sandman', 'Morfeus, o Senhor dos Sonhos, reconstrói seu reino após décadas de cativeiro.', 4),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'O Incal', 'John Difool cruza o caminho de um artefato cósmico em uma metrópole futurista.', 3),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Akira', 'Na Neo-Tóquio pós-apocalíptica, um jovem motoqueiro desperta poderes telecinéticos.', 3),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Maus', 'Relato biográfico sobre a sobrevivência ao Holocausto narrado em quadrinhos.', 2);

-- -----------------------------------------------------------------------------
-- Créditos (codigo_funcao: 1=ROTEIRISTA, 2=DESENHISTA, 3=ARTE_FINALISTA, 4=COLORISTA, 5=LETRISTA, 6=CAPISTA, 7=TRADUTOR)
-- -----------------------------------------------------------------------------
INSERT INTO tb_credito (data_cadastro, data_atualizacao, version, quadrinho_id, quadrinista_id, codigo_funcao)
VALUES (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 1, 1, 1),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 1, 2, 2),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 2, 3, 1),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 3, 6, 1),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 3, 5, 2),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 4, 4, 1),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 4, 4, 2),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 5, 8, 1);

-- -----------------------------------------------------------------------------
-- Coleções (editora_id consistente + data_fim_publicacao >= data_inicio_publicacao)
-- -----------------------------------------------------------------------------
INSERT INTO tb_colecao (data_cadastro, data_atualizacao, version, nome, descricao, data_inicio_publicacao, data_fim_publicacao, editora_id)
VALUES (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'DC Black Label', 'Clássicos e séries adultas publicadas pela Panini Comics.', DATE '2018-01-01', NULL, 1),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Universo Jodoverso', 'Obras de ficção científica de Alejandro Jodorowsky e Moebius.', DATE '2019-06-01', DATE '2023-12-01', 2),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Coleção Akira', 'Série completa em seis volumes publicada pela Editora JBC.', DATE '2017-06-01', DATE '2019-11-01', 3);

-- -----------------------------------------------------------------------------
-- Edições / Produtos (ISBN-13 válidos; edicao.editora_id == colecao.editora_id ou one-shot com colecao_id NULL)
-- codigo_tipo_capa: 1=BROCHURA, 2=CAPA_DURA, 3=ESPECIAL, 4=LUXO
-- -----------------------------------------------------------------------------
INSERT INTO tb_produto (data_cadastro, data_atualizacao, version, tipo_produto, nome, descricao, preco, estoque,
                        numero, data_publicacao, isbn, tiragem, codigo_tipo_capa, dimensoes,
                        colecao_id, editora_id, quadrinho_id)
VALUES (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'EDICAO', 'Watchmen — Edição Definitiva',
        'Volume único em capa dura com extras de bastidores e rascunhos originais.', 149.90, 25,
        1, DATE '2019-03-15', '978-0-306-40615-7', 5000, 2, '18.5x27.5 cm',
        1, 1, 1),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'EDICAO', 'Sandman Vol. 1: Prelúdios e Noturnos',
        'Primeiro arco da saga de Morfeus em acabamento especial.', 89.90, 40,
        1, DATE '2021-05-10', '978-85-7351-600-5', 3000, 3, '17x26 cm',
        1, 1, 2),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'EDICAO', 'O Incal — Edição Integral',
        'Série completa de Moebius e Jodorowsky reunida em capa dura.', 169.90, 15,
        1, DATE '2020-08-20', '978-85-7351-601-2', 4000, 2, '20x28 cm',
        2, 2, 3),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'EDICAO', 'Akira Vol. 1',
        'Primeiro volume da edição brasileira com sobrecapa e páginas coloridas.', 79.90, 30,
        1, DATE '2017-06-25', '978-85-4260-100-8', 6000, 1, '17.8x25.6 cm',
        3, 3, 4),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'EDICAO', 'Maus — Edição Completa (One-Shot)',
        'Volume único independente reunindo as duas partes da obra premiada com o Pulitzer.', 74.90, 20,
        1, DATE '2022-01-12', '978-85-4260-101-5', 3500, 1, '16x23 cm',
        NULL, 2, 5);

-- -----------------------------------------------------------------------------
-- Usuários de desenvolvimento (CPFs válidos)
-- -----------------------------------------------------------------------------
INSERT INTO tb_usuario (data_cadastro, data_atualizacao, version, keycloak_id, nome, email, cpf, telefone, ativo)
VALUES (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'kc-usr-0001', 'João Silva', 'joao.silva@email.com', '529.982.247-25', '(11) 98888-0001', TRUE),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'kc-usr-0002', 'Maria Santos', 'maria.santos@email.com', '123.456.789-09', '(21) 98888-0002', TRUE),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'kc-usr-0003', 'Pedro Oliveira', 'pedro.oliveira@email.com', '987.654.321-00', '(63) 98888-0003', TRUE),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'kc-usr-0004', 'Ana Souza', 'ana.souza@email.com', '111.444.777-35', '(31) 98888-0004', TRUE);

-- -----------------------------------------------------------------------------
-- Endereços (CEPs válidos; exatamente 1 endereço principal por usuário)
-- -----------------------------------------------------------------------------
INSERT INTO tb_endereco (data_cadastro, data_atualizacao, version, logradouro, numero, complemento, bairro, cidade, estado, cep, is_principal, usuario_id)
VALUES (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Rua das Acácias', '120', 'Apto 302', 'Jardim Paulista', 'São Paulo', 'SP', '01415-001', TRUE, 1),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Avenida Paulista', '1578', 'Bloco B', 'Bela Vista', 'São Paulo', 'SP', '01310-200', FALSE, 1),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Rua das Laranjeiras', '45', NULL, 'Laranjeiras', 'Rio de Janeiro', 'RJ', '22240-003', TRUE, 2),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Quadra 204 Sul, Alameda 10', 'Lote 15', 'Casa 2', 'Plano Diretor Sul', 'Palmas', 'TO', '77020-488', TRUE, 3),
       (CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 'Rua da Bahia', '900', 'Sala 12', 'Centro', 'Belo Horizonte', 'MG', '30160-011', TRUE, 4);
