-- =====================================================================
-- MiabeFinance : schéma initial
--
-- Ce script reproduit l'état final du schéma créé par les anciennes
-- migrations Liquibase (version JHipster). Il ne s'exécute que sur une
-- base vide : sur une base existante, Flyway pose une ligne de référence
-- (baseline) en version 1 et passe directement aux migrations suivantes.
-- =====================================================================

CREATE SEQUENCE IF NOT EXISTS sequence_generator START WITH 1050 INCREMENT BY 50;

-- ---------------------------------------------------------------------
-- Utilisateurs et rôles
-- ---------------------------------------------------------------------
CREATE TABLE jhi_user (
    id                 BIGINT       NOT NULL,
    login              VARCHAR(50)  NOT NULL,
    password_hash      VARCHAR(60)  NOT NULL,
    first_name         VARCHAR(50),
    last_name          VARCHAR(50),
    email              VARCHAR(191),
    image_url          VARCHAR(256),
    activated          BOOLEAN      NOT NULL,
    lang_key           VARCHAR(10),
    activation_key     VARCHAR(20),
    reset_key          VARCHAR(20),
    created_by         VARCHAR(50)  NOT NULL,
    created_date       TIMESTAMP,
    reset_date         TIMESTAMP,
    last_modified_by   VARCHAR(50),
    last_modified_date TIMESTAMP,
    CONSTRAINT jhi_user_pkey PRIMARY KEY (id),
    CONSTRAINT ux_user_login UNIQUE (login),
    CONSTRAINT ux_user_email UNIQUE (email)
);

CREATE TABLE jhi_authority (
    name VARCHAR(50) NOT NULL,
    CONSTRAINT jhi_authority_pkey PRIMARY KEY (name)
);

CREATE TABLE jhi_user_authority (
    user_id        BIGINT      NOT NULL,
    authority_name VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id, authority_name),
    CONSTRAINT fk_authority_name FOREIGN KEY (authority_name) REFERENCES jhi_authority (name),
    CONSTRAINT fk_user_id FOREIGN KEY (user_id) REFERENCES jhi_user (id)
);

-- ---------------------------------------------------------------------
-- Organisation : gérants, agences, agents, clients
-- ---------------------------------------------------------------------
CREATE TABLE gerant (
    id        BIGINT       NOT NULL,
    nom       VARCHAR(255) NOT NULL,
    prenoms   VARCHAR(255) NOT NULL,
    email     VARCHAR(255) NOT NULL,
    telephone VARCHAR(255) NOT NULL,
    CONSTRAINT gerant_pkey PRIMARY KEY (id),
    CONSTRAINT fk_gerant__user_id FOREIGN KEY (id) REFERENCES jhi_user (id)
);

CREATE TABLE agence (
    id           BIGINT       NOT NULL,
    nom          VARCHAR(255) NOT NULL,
    localisation VARCHAR(255) NOT NULL,
    code_agence  VARCHAR(255) NOT NULL,
    contact      VARCHAR(255) NOT NULL,
    ville        VARCHAR(255) NOT NULL,
    gerant_id    BIGINT,
    CONSTRAINT agence_pkey PRIMARY KEY (id),
    CONSTRAINT ux_agence__code_agence UNIQUE (code_agence),
    CONSTRAINT fk_agence__gerant_id FOREIGN KEY (gerant_id) REFERENCES gerant (id)
);

CREATE TABLE agent (
    id                     BIGINT       NOT NULL,
    nom                    VARCHAR(255) NOT NULL,
    prenoms                VARCHAR(255) NOT NULL,
    telephone              VARCHAR(255) NOT NULL,
    email                  VARCHAR(255) NOT NULL,
    adresse                VARCHAR(255) NOT NULL,
    situation_matrimoniale VARCHAR(255) NOT NULL,
    lieu_naissance         VARCHAR(255) NOT NULL,
    date_naissance         DATE         NOT NULL,
    agence_id              BIGINT       NOT NULL,
    CONSTRAINT agent_pkey PRIMARY KEY (id),
    CONSTRAINT fk_agent__user_id FOREIGN KEY (id) REFERENCES jhi_user (id),
    CONSTRAINT fk_agent__agence_id FOREIGN KEY (agence_id) REFERENCES agence (id)
);

CREATE TABLE client (
    id            BIGINT         NOT NULL,
    nom           VARCHAR(255)   NOT NULL,
    prenoms       VARCHAR(255)   NOT NULL,
    telephone     VARCHAR(255)   NOT NULL,
    email         VARCHAR(255)   NOT NULL,
    solde         DECIMAL(21, 2) NOT NULL,
    adresse       VARCHAR(255)   NOT NULL,
    agent_id      BIGINT,
    numero_compte VARCHAR(6),
    actif         BOOLEAN        DEFAULT TRUE NOT NULL,
    CONSTRAINT client_pkey PRIMARY KEY (id),
    CONSTRAINT ux_client__email UNIQUE (email),
    CONSTRAINT ux_client_numero_compte UNIQUE (numero_compte),
    CONSTRAINT fk_client__user_id FOREIGN KEY (id) REFERENCES jhi_user (id),
    CONSTRAINT fk_client__agent_id FOREIGN KEY (agent_id) REFERENCES agent (id)
);

-- ---------------------------------------------------------------------
-- Tontines, prêts, transactions, paiements
-- ---------------------------------------------------------------------
CREATE TABLE tontine (
    id                             BIGINT         NOT NULL,
    code_tontine                   VARCHAR(255)   NOT NULL,
    nom                            VARCHAR(255)   NOT NULL,
    description                    VARCHAR(255)   NOT NULL,
    montant_cotisation             DECIMAL(21, 2) NOT NULL,
    frequence                      VARCHAR(255)   NOT NULL,
    date_debut                     DATE           NOT NULL,
    date_fin                       DATE           NOT NULL,
    statut                         VARCHAR(255)   NOT NULL,
    agence_id                      BIGINT         NOT NULL,
    nombre_max_participants        INTEGER        DEFAULT 10 NOT NULL,
    demande_suppression_envoyee    BOOLEAN        DEFAULT FALSE,
    date_demande_suppression       DATE,
    motif_demande_suppression      VARCHAR(500),
    suppression_approuvee          BOOLEAN,
    date_traitement_suppression    DATE,
    motif_refus_suppression        VARCHAR(500),
    agent_demandeur_suppression_id BIGINT,
    montant_periodique             DECIMAL(21, 2),
    gerant_validateur_id           BIGINT,
    CONSTRAINT tontine_pkey PRIMARY KEY (id),
    CONSTRAINT ux_tontine__code_tontine UNIQUE (code_tontine),
    CONSTRAINT fk_tontine__agence_id FOREIGN KEY (agence_id) REFERENCES agence (id),
    CONSTRAINT fk_tontine__agent_demandeur_suppression_id FOREIGN KEY (agent_demandeur_suppression_id) REFERENCES agent (id),
    CONSTRAINT fk_tontine__gerant_validateur_id FOREIGN KEY (gerant_validateur_id) REFERENCES gerant (id)
);

CREATE TABLE rel_tontine__clients (
    clients_id BIGINT NOT NULL,
    tontine_id BIGINT NOT NULL,
    PRIMARY KEY (tontine_id, clients_id),
    CONSTRAINT fk_rel_tontine__clients__tontine_id FOREIGN KEY (tontine_id) REFERENCES tontine (id),
    CONSTRAINT fk_rel_tontine__clients__clients_id FOREIGN KEY (clients_id) REFERENCES client (id)
);

CREATE TABLE pret (
    id                     BIGINT         NOT NULL,
    montant                DECIMAL(21, 2) NOT NULL,
    datedemande            DATE           NOT NULL,
    date_approval          DATE           NOT NULL,
    taux_interet           DECIMAL(21, 2) NOT NULL,
    duree                  INTEGER        NOT NULL,
    raison                 VARCHAR(255)   NOT NULL,
    garanties              VARCHAR(255)   NOT NULL,
    statut                 VARCHAR(255)   NOT NULL,
    reference              VARCHAR(255)   NOT NULL,
    client_id              BIGINT         NOT NULL,
    agent_id               BIGINT         NOT NULL,
    justification          TEXT,
    piece_identite         TEXT,
    photo_identite         TEXT,
    plan_remboursement     TEXT,
    profession             VARCHAR(255),
    employeur              VARCHAR(255),
    document_professionnel TEXT,
    revenus_mensuels       DECIMAL(21, 2),
    documents_revenus      TEXT,
    autres_revenus         TEXT,
    nom_garant1            VARCHAR(255),
    photo_garant1          TEXT,
    nom_garant2            VARCHAR(255),
    photo_garant2          TEXT,
    engagement_garants     TEXT,
    collateral             TEXT,
    cni_garant1            TEXT,
    telephone_garant1      VARCHAR(255),
    email_garant1          VARCHAR(255),
    cni_garant2            TEXT,
    telephone_garant2      VARCHAR(255),
    email_garant2          VARCHAR(255),
    CONSTRAINT pret_pkey PRIMARY KEY (id),
    CONSTRAINT fk_pret__client_id FOREIGN KEY (client_id) REFERENCES client (id),
    CONSTRAINT fk_pret__agent_id FOREIGN KEY (agent_id) REFERENCES agent (id)
);

CREATE TABLE transaction (
    id               BIGINT       NOT NULL,
    montant          VARCHAR(255) NOT NULL,
    type_transaction VARCHAR(255) NOT NULL,
    mode_paiement    VARCHAR(255) NOT NULL,
    client_id        BIGINT       NOT NULL,
    tontine_id       BIGINT,
    pret_id          BIGINT,
    CONSTRAINT transaction_pkey PRIMARY KEY (id),
    CONSTRAINT fk_transaction__client_id FOREIGN KEY (client_id) REFERENCES client (id),
    CONSTRAINT fk_transaction__tontine_id FOREIGN KEY (tontine_id) REFERENCES tontine (id),
    CONSTRAINT fk_transaction__pret_id FOREIGN KEY (pret_id) REFERENCES pret (id)
);

CREATE TABLE paiement (
    id                     BIGINT         NOT NULL,
    montant                DECIMAL(21, 2) NOT NULL,
    statut                 VARCHAR(255)   NOT NULL,
    reference_externe      VARCHAR(255),
    transaction_id_fedapay VARCHAR(255),
    moyen_paiement         VARCHAR(255),
    numero_telephone       VARCHAR(255),
    date_creation          TIMESTAMP      NOT NULL,
    date_paiement          TIMESTAMP,
    message_erreur         VARCHAR(500),
    description            VARCHAR(500),
    client_id              BIGINT         NOT NULL,
    tontine_id             BIGINT,
    CONSTRAINT paiement_pkey PRIMARY KEY (id),
    CONSTRAINT fk_paiement__client_id FOREIGN KEY (client_id) REFERENCES client (id),
    CONSTRAINT fk_paiement__tontine_id FOREIGN KEY (tontine_id) REFERENCES tontine (id)
);

CREATE TABLE statut_paiement_tontine (
    id            BIGINT GENERATED BY DEFAULT AS IDENTITY NOT NULL,
    periode       DATE           NOT NULL,
    montant       DECIMAL(21, 2) NOT NULL,
    statut        VARCHAR(255)   NOT NULL,
    date_paiement DATE,
    client_id     BIGINT         NOT NULL,
    tontine_id    BIGINT         NOT NULL,
    CONSTRAINT statut_paiement_tontine_pkey PRIMARY KEY (id),
    CONSTRAINT fk_statut_paiement_client_id FOREIGN KEY (client_id) REFERENCES client (id),
    CONSTRAINT fk_statut_paiement_tontine_id FOREIGN KEY (tontine_id) REFERENCES tontine (id)
);

-- ---------------------------------------------------------------------
-- Demandes (adhésion, suppression, modification, désactivation)
-- ---------------------------------------------------------------------
CREATE TABLE demande_adhesion (
    id                             BIGINT NOT NULL,
    date_demande                   DATE   NOT NULL,
    date_traitement                DATE,
    statut                         VARCHAR(50),
    client_id                      BIGINT,
    tontine_id                     BIGINT,
    agent_traitant_id              BIGINT,
    justificatif                   VARCHAR(500),
    demande_suppression_envoyee    BOOLEAN DEFAULT FALSE,
    date_demande_suppression       DATE,
    motif_demande_suppression      VARCHAR(500),
    suppression_approuvee          BOOLEAN,
    date_traitement_suppression    DATE,
    motif_refus_suppression        VARCHAR(500),
    agent_demandeur_suppression_id BIGINT,
    CONSTRAINT demande_adhesion_pkey PRIMARY KEY (id),
    CONSTRAINT fk_demande_adhesion_client_id FOREIGN KEY (client_id) REFERENCES client (id),
    CONSTRAINT fk_demande_adhesion_tontine_id FOREIGN KEY (tontine_id) REFERENCES tontine (id),
    CONSTRAINT fk_demande_adhesion_agent_traitant_id FOREIGN KEY (agent_traitant_id) REFERENCES agent (id),
    CONSTRAINT fk_demande_adhesion__agent_demandeur_suppression_id FOREIGN KEY (agent_demandeur_suppression_id) REFERENCES agent (id)
);

CREATE TABLE demande_suppression (
    id                 BIGINT NOT NULL,
    date_demande       DATE   NOT NULL,
    date_traitement    DATE,
    motif              VARCHAR(255),
    statut             VARCHAR(255),
    tontine_id         BIGINT,
    agent_demandeur_id BIGINT,
    gerant_traitant_id BIGINT,
    CONSTRAINT demande_suppression_pkey PRIMARY KEY (id),
    CONSTRAINT fk_demande_suppression__tontine_id FOREIGN KEY (tontine_id) REFERENCES tontine (id),
    CONSTRAINT fk_demande_suppression__agent_demandeur_id FOREIGN KEY (agent_demandeur_id) REFERENCES agent (id),
    CONSTRAINT fk_demande_suppression__gerant_traitant_id FOREIGN KEY (gerant_traitant_id) REFERENCES gerant (id)
);

CREATE TABLE demande_modification_tontine (
    id                 BIGINT GENERATED BY DEFAULT AS IDENTITY NOT NULL,
    date_demande       DATE         NOT NULL,
    date_traitement    DATE,
    motif              TEXT         NOT NULL,
    statut             VARCHAR(255) NOT NULL,
    tontine_id         BIGINT       NOT NULL,
    agent_demandeur_id BIGINT       NOT NULL,
    gerant_traitant_id BIGINT,
    CONSTRAINT demande_modification_tontine_pkey PRIMARY KEY (id),
    CONSTRAINT fk_demande_modif_tontine_id FOREIGN KEY (tontine_id) REFERENCES tontine (id),
    CONSTRAINT fk_demande_modif_agent_id FOREIGN KEY (agent_demandeur_id) REFERENCES agent (id),
    CONSTRAINT fk_demande_modif_gerant_id FOREIGN KEY (gerant_traitant_id) REFERENCES gerant (id)
);

CREATE TABLE demande_desactivation_client (
    id                 BIGINT GENERATED BY DEFAULT AS IDENTITY NOT NULL,
    date_demande       DATE         NOT NULL,
    date_traitement    DATE,
    motif              TEXT         NOT NULL,
    action             VARCHAR(255) NOT NULL,
    statut             VARCHAR(255) NOT NULL,
    client_id          BIGINT       NOT NULL,
    agent_demandeur_id BIGINT       NOT NULL,
    gerant_traitant_id BIGINT,
    CONSTRAINT demande_desactivation_client_pkey PRIMARY KEY (id),
    CONSTRAINT fk_demande_desact_client_id FOREIGN KEY (client_id) REFERENCES client (id),
    CONSTRAINT fk_demande_desact_agent_id FOREIGN KEY (agent_demandeur_id) REFERENCES agent (id),
    CONSTRAINT fk_demande_desact_gerant_id FOREIGN KEY (gerant_traitant_id) REFERENCES gerant (id)
);

-- ---------------------------------------------------------------------
-- Historiques et rapports
-- ---------------------------------------------------------------------
CREATE TABLE historique_agence (
    id                BIGINT GENERATED BY DEFAULT AS IDENTITY NOT NULL,
    date_modification DATE         NOT NULL,
    type_modification VARCHAR(255) NOT NULL,
    details           TEXT         NOT NULL,
    agence_id         BIGINT       NOT NULL,
    utilisateur_id    BIGINT       NOT NULL,
    CONSTRAINT historique_agence_pkey PRIMARY KEY (id),
    CONSTRAINT fk_historique_agence_id FOREIGN KEY (agence_id) REFERENCES agence (id),
    CONSTRAINT fk_historique_utilisateur_id FOREIGN KEY (utilisateur_id) REFERENCES jhi_user (id)
);

CREATE TABLE historique_supression (
    id                       BIGINT       NOT NULL,
    date_suppression         DATE         NOT NULL,
    type_entite              VARCHAR(100) NOT NULL,
    entite_id                BIGINT,
    nom_entite               VARCHAR(255),
    details_entite           VARCHAR(1000),
    motif_suppression        VARCHAR(500),
    date_demande_suppression DATE,
    date_validation_gerant   DATE,
    date_validation_agent    DATE,
    agent_demandeur_id       BIGINT,
    gerant_validateur_id     BIGINT,
    CONSTRAINT historique_supression_pkey PRIMARY KEY (id),
    CONSTRAINT fk_historique_supression__agent_demandeur_id FOREIGN KEY (agent_demandeur_id) REFERENCES agent (id),
    CONSTRAINT fk_historique_supression__gerant_validateur_id FOREIGN KEY (gerant_validateur_id) REFERENCES gerant (id)
);

CREATE TABLE rapport (
    id                     BIGINT GENERATED BY DEFAULT AS IDENTITY NOT NULL,
    date_generation        DATE         NOT NULL,
    date_periode_debut     DATE         NOT NULL,
    date_periode_fin       DATE         NOT NULL,
    type                   VARCHAR(255) NOT NULL,
    contenu                TEXT         NOT NULL,
    genere_automatiquement BOOLEAN      NOT NULL,
    gerant_id              BIGINT,
    agent_id               BIGINT,
    CONSTRAINT rapport_pkey PRIMARY KEY (id),
    CONSTRAINT fk_rapport_gerant_id FOREIGN KEY (gerant_id) REFERENCES gerant (id),
    CONSTRAINT fk_rapport_agent_id FOREIGN KEY (agent_id) REFERENCES agent (id)
);

-- ---------------------------------------------------------------------
-- Données de départ : rôles et compte administrateur
-- (mot de passe « admin » : à changer dès la première connexion)
-- ---------------------------------------------------------------------
INSERT INTO jhi_authority (name) VALUES ('ROLE_ADMIN'), ('ROLE_USER'), ('ROLE_AGENT'), ('ROLE_CLIENT'), ('ROLE_GERANT');

INSERT INTO jhi_user (id, login, password_hash, first_name, last_name, email, activated, lang_key, created_by, created_date)
VALUES (1, 'admin', '$2a$10$gSAhZrxMllrbgj/kkK9UceBPpChGWJA7SYIb1Mqo.n5aNLq1/oRrC', 'Administrator', 'Administrator', 'admin@localhost', TRUE, 'fr', 'system', CURRENT_TIMESTAMP);

INSERT INTO jhi_user_authority (user_id, authority_name) VALUES (1, 'ROLE_ADMIN'), (1, 'ROLE_USER');
