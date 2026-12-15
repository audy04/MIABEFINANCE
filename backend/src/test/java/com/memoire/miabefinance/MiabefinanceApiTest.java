package com.memoire.miabefinance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.memoire.miabefinance.repository.DemandeSuppressionRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Démarre l'application complète sur une base H2 (mode PostgreSQL) construite par Flyway,
 * puis vérifie l'authentification, la pagination et le cloisonnement des données client.
 */
@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=validate")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MiabefinanceApiTest {

    /** Hachage BCrypt de « admin », déjà utilisé pour le compte administrateur de V1. */
    private static final String HASH_ADMIN = "$2a$10$gSAhZrxMllrbgj/kkK9UceBPpChGWJA7SYIb1Mqo.n5aNLq1/oRrC";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private ObjectMapper json;

    @Autowired
    private DemandeSuppressionRepository demandeSuppressionRepository;

    @BeforeAll
    void donnees() {
        utilisateur(10, "gerant1", "ROLE_GERANT");
        jdbc.update("INSERT INTO gerant (id, nom, prenoms, email, telephone) VALUES (10, 'Kossi', 'Ama', 'gerant1@test.tg', '90000010')");
        jdbc.update(
            "INSERT INTO agence (id, nom, localisation, code_agence, contact, ville, gerant_id) VALUES (20, 'Agence Centre', 'Bè', 'AG-01', '90000020', 'Lomé', 10)"
        );
        utilisateur(11, "agent1", "ROLE_AGENT");
        jdbc.update(
            "INSERT INTO agent (id, nom, prenoms, telephone, email, adresse, situation_matrimoniale, lieu_naissance, date_naissance, agence_id) " +
            "VALUES (11, 'Agbo', 'Yao', '90000011', 'agent1@test.tg', 'Lomé', 'CELIBATAIRE', 'Lomé', DATE '1995-01-01', 20)"
        );
        client(12, "client1", "100012");
        client(13, "client2", "100013");
        jdbc.update("INSERT INTO transaction (id, montant, type_transaction, mode_paiement, client_id) VALUES (30, '5000', 'DEPOT', 'TMONEY', 12)");
        jdbc.update("INSERT INTO transaction (id, montant, type_transaction, mode_paiement, client_id) VALUES (31, '7000', 'DEPOT', 'FLOOZ', 13)");
        jdbc.update("INSERT INTO transaction (id, montant, type_transaction, mode_paiement, client_id) VALUES (32, '2000', 'RETRAIT', 'FLOOZ', 13)");
    }

    private void utilisateur(long id, String login, String role) {
        jdbc.update(
            "INSERT INTO jhi_user (id, login, password_hash, email, activated, lang_key, created_by) VALUES (?, ?, ?, ?, TRUE, 'fr', 'test')",
            id,
            login,
            HASH_ADMIN,
            login + "@test.tg"
        );
        jdbc.update("INSERT INTO jhi_user_authority (user_id, authority_name) VALUES (?, ?)", id, role);
    }

    private void client(long id, String login, String numeroCompte) {
        utilisateur(id, login, "ROLE_CLIENT");
        jdbc.update(
            "INSERT INTO client (id, nom, prenoms, telephone, email, solde, adresse, agent_id, numero_compte) VALUES (?, ?, 'Test', '9000', ?, 0, 'Lomé', 11, ?)",
            id,
            login,
            login + "@client.tg",
            numeroCompte
        );
    }

    private String jeton(String login) throws Exception {
        String body = mvc
            .perform(
                post("/api/authenticate")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"username\":\"" + login + "\",\"password\":\"admin\"}")
            )
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
        JsonNode node = json.readTree(body);
        return "Bearer " + node.get("id_token").asText();
    }

    @Test
    void lesDeuxMigrationsFlywaySontAppliquees() {
        Integer versions = jdbc.queryForObject("SELECT COUNT(*) FROM \"flyway_schema_history\" WHERE \"success\" = TRUE AND \"version\" IS NOT NULL", Integer.class);
        assertThat(versions).isEqualTo(2);
    }

    @Test
    void laTableDemandeSuppressionCorrespondALEntite() {
        assertThat(demandeSuppressionRepository.findAll()).isEmpty();
    }

    @Test
    void sansJetonLApiRepond401() throws Exception {
        mvc.perform(get("/api/agences")).andExpect(status().isUnauthorized());
    }

    @Test
    void mauvaisMotDePasseRepond401() throws Exception {
        mvc
            .perform(post("/api/authenticate").contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"admin\",\"password\":\"faux\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void lAdministrateurSeConnecteEtLitSonCompte() throws Exception {
        mvc
            .perform(get("/api/account").header("Authorization", jeton("admin")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.login").value("admin"))
            .andExpect(jsonPath("$.authorities").value(org.hamcrest.Matchers.hasItem("ROLE_ADMIN")));
    }

    @Test
    void laListeDesAgencesEstPaginee() throws Exception {
        mvc
            .perform(get("/api/agences?page=0&size=20").header("Authorization", jeton("gerant1")))
            .andExpect(status().isOk())
            .andExpect(header().string("X-Total-Count", "1"))
            .andExpect(jsonPath("$[0].codeAgence").value("AG-01"));
    }

    @Test
    void unClientNeVoitQueSesTransactions() throws Exception {
        mvc
            .perform(get("/api/transactions").header("Authorization", jeton("client2")))
            .andExpect(status().isOk())
            .andExpect(header().string("X-Total-Count", "2"))
            .andExpect(jsonPath("$[*].id").value(org.hamcrest.Matchers.containsInAnyOrder(31, 32)));
    }

    @Test
    void laRechercheDeClientsFiltreSansTenirCompteDeLaCasse() throws Exception {
        mvc
            .perform(get("/api/clients/_search?query=CLIENT2&page=0&size=20").header("Authorization", jeton("agent1")))
            .andExpect(status().isOk())
            .andExpect(header().string("X-Total-Count", "1"))
            .andExpect(jsonPath("$[0].id").value(13));
    }

    @Test
    void lesJokersSqlDeLaRechercheSontEchappes() throws Exception {
        mvc
            .perform(get("/api/clients/_search").param("query", "%").header("Authorization", jeton("agent1")))
            .andExpect(status().isOk())
            .andExpect(header().string("X-Total-Count", "0"));
    }

    @Test
    void laRechercheDeTransactionsResteLimiteeAuClient() throws Exception {
        mvc
            .perform(get("/api/transactions/_search?query=000").header("Authorization", jeton("client2")))
            .andExpect(status().isOk())
            .andExpect(header().string("X-Total-Count", "2"))
            .andExpect(jsonPath("$[*].id").value(org.hamcrest.Matchers.containsInAnyOrder(31, 32)));
        mvc
            .perform(get("/api/transactions/_search?query=000").header("Authorization", jeton("agent1")))
            .andExpect(status().isOk())
            .andExpect(header().string("X-Total-Count", "3"));
    }

    @Test
    void toutesLesRecherchesRepondent() throws Exception {
        String jeton = jeton("gerant1");
        for (String ressource : new String[] { "agences", "agents", "clients", "gerants", "tontines", "prets", "demande-adhesions", "transactions" }) {
            mvc.perform(get("/api/" + ressource + "/_search?query=a").header("Authorization", jeton)).andExpect(status().isOk());
        }
    }

    @Test
    void unAgentVoitToutesLesTransactions() throws Exception {
        mvc
            .perform(get("/api/transactions").header("Authorization", jeton("agent1")))
            .andExpect(status().isOk())
            .andExpect(header().string("X-Total-Count", "3"));
    }

    @Test
    void leTableauDeBordClientRepond() throws Exception {
        mvc
            .perform(get("/api/client/dashboard").header("Authorization", jeton("client1")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.clientId").value(12));
    }

    @Test
    void lesListesDuGerantRepondent() throws Exception {
        String jeton = jeton("gerant1");
        for (String url : new String[] {
            "/api/gerant/agences",
            "/api/gerant/agents",
            "/api/gerant/clients",
            "/api/gerant/tontines",
            "/api/gerant/demandes-modification",
            "/api/gerant/demandes-desactivation",
            "/api/gerant/demandes-suppression",
            "/api/historique-supressions/all",
            "/api/tontines/demandes-suppression-en-attente",
        }) {
            mvc.perform(get(url).header("Authorization", jeton)).andDo(r -> { if (r.getResponse().getStatus() != 200) System.out.println("ECHEC " + url + " -> " + r.getResponse().getContentAsString()); }).andExpect(status().isOk());
        }
    }

    @Test
    void lesListesDeLAgentRepondent() throws Exception {
        String jeton = jeton("agent1");
        for (String url : new String[] {
            "/api/agent/dashboard/11",
            "/api/agent/demandes-adhesion/11",
            "/api/agent/demandes-pret/11",
            "/api/agent/tontines?agentId=11",
            "/api/tontines/suppressions-approuvees-en-attente",
        }) {
            mvc.perform(get(url).header("Authorization", jeton)).andDo(r -> { if (r.getResponse().getStatus() != 200) System.out.println("ECHEC " + url + " -> " + r.getResponse().getContentAsString()); }).andExpect(status().isOk());
        }
    }

    @Test
    void lesListesDuClientRepondent() throws Exception {
        String jeton = jeton("client1");
        for (String url : new String[] {
            "/api/client/mes-tontines",
            "/api/client/tontines-disponibles",
            "/api/client/mes-demandes-adhesion",
            "/api/client/mes-prets",
            "/api/paiements",
        }) {
            mvc.perform(get(url).header("Authorization", jeton)).andDo(r -> { if (r.getResponse().getStatus() != 200) System.out.println("ECHEC " + url + " -> " + r.getResponse().getContentAsString()); }).andExpect(status().isOk());
        }
    }

    @Test
    void laSanteEstPublique() throws Exception {
        mvc.perform(get("/management/health")).andExpect(status().isOk());
    }
}
