-- =====================================================================
-- Dados de teste. NAO e migration: rode na mao, com o banco zerado,
-- depois que o back subir (o Flyway cria as tabelas).
--   docker compose exec -T db sh -c 'psql -U "$POSTGRES_USER" -d "$POSTGRES_DB"' < scripts/dados-teste-dev.sql
--
-- Senha dos usuarios de teste: Teste@2026 (o admin@scmaf.local vem da V1, senha Scmaf@2026).
-- Pode rodar de novo: o que ja existe e ignorado.
--
-- OAG, UC e areas de manejo: os do Cenario TED v03 (Adm. 2.3, 3.4 e 4.4).
-- Ficam FORA, para cadastrar ao vivo na apresentacao (Adm. 2.4 e 3.5):
--   OAG SIMA; UCs APA-RP e RPPN-SB (do INEMA); Area de Manejo de Trilhas (FLONA-IPANEMA).
--
-- O cenario so traz nome e sigla. Por decisao da equipe:
--   * diretores-gerais, gestores e responsaveis tecnicos tem NOMES FICTICIOS;
--     e-mails e telefones ficam vazios (sao opcionais);
--   * as siglas das areas de manejo foram definidas pela equipe (iniciais do nome);
--   * os tipos de manejo (QA-10) saem do proprio nome de cada area.
-- =====================================================================

SET client_encoding = 'UTF8';

-- ---------------------------------------------------------------------
-- Usuarios de teste e perfis
-- ---------------------------------------------------------------------
INSERT INTO usuario (login, senha_hash, nome, email, status) VALUES
        ('colaborador@scmaf.local', '$2b$10$2rU6SqvPtH4SPNb8QLP25Oxap8cQvlMmjBbWR4ygahSlAfkwU1xWK', 'Colaborador de teste', 'colaborador@scmaf.local', 'ATIVO'),
        ('usuario@scmaf.local',     '$2b$10$2rU6SqvPtH4SPNb8QLP25Oxap8cQvlMmjBbWR4ygahSlAfkwU1xWK', 'Usuario de teste',     'usuario@scmaf.local',     'ATIVO'),
        ('duplo@scmaf.local',       '$2b$10$2rU6SqvPtH4SPNb8QLP25Oxap8cQvlMmjBbWR4ygahSlAfkwU1xWK', 'Dois perfis',          'duplo@scmaf.local',       'ATIVO'),
        ('inativo@scmaf.local',     '$2b$10$2rU6SqvPtH4SPNb8QLP25Oxap8cQvlMmjBbWR4ygahSlAfkwU1xWK', 'Usuario inativo',      'inativo@scmaf.local',     'INATIVO')
    ON CONFLICT (login) DO NOTHING;

INSERT INTO usuario_perfil (usuario_id, perfil)
SELECT u.id, p.perfil
FROM usuario u
         JOIN (VALUES
            ('colaborador@scmaf.local', 'COLABORADOR'),
            ('usuario@scmaf.local',     'USUARIO'),
            ('duplo@scmaf.local',       'COLABORADOR'),
            ('duplo@scmaf.local',       'USUARIO'),
            ('inativo@scmaf.local',     'USUARIO')
        ) AS p(login, perfil) ON p.login = u.login
    ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------------------
-- Orgaos Ambientais Gestores (Cenario Adm. 2.3). Diretores ficticios.
-- ---------------------------------------------------------------------
INSERT INTO oag (sigla, nome, diretor_nome, diretor_cargo) VALUES
        ('IBAMA',  'Instituto Brasileiro do Meio Ambiente e dos Recursos Naturais Renováveis', 'Helena Prado Matos',  'Diretor(a)-geral'),
        ('ICMBIO', 'Instituto Chico Mendes de Conservação da Biodiversidade',                  'Rafael Nogueira Lins', 'Diretor(a)-geral'),
        ('INEMA',  'Instituto do Meio Ambiente e Recursos Hídricos da Bahia',                  'Carla Menezes Rocha',  'Diretor(a)-geral')
    ON CONFLICT (sigla) DO NOTHING;

-- ---------------------------------------------------------------------
-- Unidades de Conservacao (Cenario Adm. 3.4), todas do ICMBio. Gestores ficticios.
-- ---------------------------------------------------------------------
INSERT INTO unidade_conservacao (sigla, nome, gestor_nome, gestor_cargo, oag_id)
SELECT uc.sigla, uc.nome, uc.gestor, 'Gestor(a) da UC', o.id
FROM (VALUES
        ('PARNA-CD',      'Parque Nacional da Chapada Diamantina',           'Tiago Almeida Sá'),
        ('REBIO-UNA',     'Reserva Biológica do Una',                        'Juliana Costa Ribeiro'),
        ('APA-PRATIGI',   'Área de Proteção Ambiental do Pratigi',           'Marcos Vieira Dantas'),
        ('FLONA-IPANEMA', 'Floresta Nacional de Ipanema',                    'Patrícia Lopes Freire'),
        ('RESEX-COR',     'Reserva Extrativista Marinha do Corumbau',        'André Santana Brito')
    ) AS uc(sigla, nome, gestor)
         JOIN oag o ON o.sigla = 'ICMBIO'
    ON CONFLICT (sigla) DO NOTHING;

-- ---------------------------------------------------------------------
-- Tipos de manejo (QA-10): um por area, tirado do nome da area.
-- "Manejo de trilhas" ja fica pronto para a area cadastrada ao vivo.
-- ---------------------------------------------------------------------
INSERT INTO tipo_manejo (nome) VALUES
        ('Manejo sustentável'),
        ('Preservação permanente'),
        ('Pesquisa científica'),
        ('Restauração florestal'),
        ('Manejo de trilhas')
    ON CONFLICT (nome) DO NOTHING;

-- ---------------------------------------------------------------------
-- Areas de manejo (Cenario Adm. 4.4). Siglas da equipe; responsaveis ficticios.
-- ---------------------------------------------------------------------
INSERT INTO area_manejo (sigla, descricao, responsavel_nome, responsavel_cargo, uc_id)
SELECT a.sigla, a.descricao, a.responsavel, 'Responsável técnico(a)', uc.id
FROM (VALUES
        ('AMS-MATA-ATL', 'Área de Manejo Sustentável de Mata Atlântica', 'Lúcia Barreto Neves',   'REBIO-UNA'),
        ('APP-RIO-UNA',  'Área de Preservação Permanente do Rio Una',    'Fernando Reis Queiroz', 'REBIO-UNA'),
        ('APC-FAUNA',    'Área de Pesquisa Científica de Fauna',         'Beatriz Moura Teles',   'REBIO-UNA'),
        ('ARF-IPANEMA',  'Área de Restauração Florestal',                'Gustavo Pires Araújo',  'FLONA-IPANEMA')
    ) AS a(sigla, descricao, responsavel, uc_sigla)
         JOIN unidade_conservacao uc ON uc.sigla = a.uc_sigla
    ON CONFLICT (sigla) DO NOTHING;

INSERT INTO area_manejo_tipo (area_id, tipo_manejo_id)
SELECT a.id, t.id
FROM (VALUES
        ('AMS-MATA-ATL', 'Manejo sustentável'),
        ('APP-RIO-UNA',  'Preservação permanente'),
        ('APC-FAUNA',    'Pesquisa científica'),
        ('ARF-IPANEMA',  'Restauração florestal')
    ) AS v(area_sigla, tipo_nome)
         JOIN area_manejo a ON a.sigla = v.area_sigla
         JOIN tipo_manejo t ON t.nome  = v.tipo_nome
    ON CONFLICT DO NOTHING;

-- ---------------------------------------------------------------------
-- Colaborador de teste e fiscal da REBIO-UNA (RF21, RN05).
-- O duplo@ continua sem fiscal (testa o 422 da RN17).
-- ---------------------------------------------------------------------
INSERT INTO fiscal (usuario_id, matricula, unidade_conservacao_id)
SELECT u.id, 'F-0001', uc.id
FROM usuario u, unidade_conservacao uc
WHERE u.login = 'colaborador@scmaf.local' AND uc.sigla = 'REBIO-UNA'
    ON CONFLICT DO NOTHING;
