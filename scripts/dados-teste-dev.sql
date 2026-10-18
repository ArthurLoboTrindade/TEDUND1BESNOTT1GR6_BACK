-- =====================================================================
-- Usuarios de teste para desenvolvimento. NAO e migration: rode na mao.
-- Senha de todos: Teste@2026 (o admin@scmaf.local vem da V1, senha Scmaf@2026)
-- Pode rodar quantas vezes quiser: o que ja existe e ignorado.
-- =====================================================================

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

-- Colaborador e fiscal (RF21). A UC entra quando o card da UC existir.
INSERT INTO fiscal (usuario_id, matricula)
SELECT id, 'F-0001' FROM usuario WHERE login = 'colaborador@scmaf.local'
    ON CONFLICT DO NOTHING;