-- Script pour vérifier et créer un utilisateur admin
-- Connectez-vous à votre base de données PostgreSQL et exécutez ce script

-- 1. D'abord, vérifier si des utilisateurs existent
SELECT COUNT(*) as total_users FROM jhi_user;

-- 2. Vérifier les utilisateurs existants
SELECT id, login, first_name, last_name, email, activated
FROM jhi_user;

-- 3. Si aucun utilisateur n'existe, créer un utilisateur admin
-- IMPORTANT: Exécutez cette partie UNIQUEMENT si aucun utilisateur n'existe

-- Insérer l'autorité ROLE_ADMIN si elle n'existe pas
INSERT INTO jhi_authority (name)
VALUES ('ROLE_ADMIN')
ON CONFLICT (name) DO NOTHING;

-- Insérer l'autorité ROLE_USER si elle n'existe pas
INSERT INTO jhi_authority (name)
VALUES ('ROLE_USER')
ON CONFLICT (name) DO NOTHING;

-- Créer un utilisateur admin
-- Le mot de passe est "admin" hashé avec BCrypt
INSERT INTO jhi_user (
    id,
    login,
    password_hash,
    first_name,
    last_name,
    email,
    activated,
    lang_key,
    created_by,
    created_date
)
VALUES (
    nextval('sequence_generator'),
    'admin',
    '$2a$10$gSAhZrxMllrbgj/kkK9UceBPpChGWJA7SYIb1Mqo.n5aNLq1/oRrC', -- mot de passe: admin
    'Administrator',
    'Administrator',
    'admin@localhost',
    true,
    'fr',
    'system',
    NOW()
)
ON CONFLICT (login) DO NOTHING;

-- Associer les rôles à l'utilisateur admin
INSERT INTO jhi_user_authority (user_id, authority_name)
SELECT u.id, 'ROLE_ADMIN'
FROM jhi_user u
WHERE u.login = 'admin'
ON CONFLICT DO NOTHING;

INSERT INTO jhi_user_authority (user_id, authority_name)
SELECT u.id, 'ROLE_USER'
FROM jhi_user u
WHERE u.login = 'admin'
ON CONFLICT DO NOTHING;

-- 4. Vérifier que l'utilisateur a été créé
SELECT u.id, u.login, u.first_name, u.last_name, u.email, u.activated,
       string_agg(ua.authority_name, ', ') as authorities
FROM jhi_user u
LEFT JOIN jhi_user_authority ua ON u.id = ua.user_id
WHERE u.login = 'admin'
GROUP BY u.id, u.login, u.first_name, u.last_name, u.email, u.activated;
