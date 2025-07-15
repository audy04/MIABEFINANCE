package com.memoire.miabefinance.web.rest;

import static com.memoire.miabefinance.domain.PretAsserts.*;
import static com.memoire.miabefinance.web.rest.TestUtil.createUpdateProxyForBean;
import static com.memoire.miabefinance.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.memoire.miabefinance.IntegrationTest;
import com.memoire.miabefinance.domain.Agent;
import com.memoire.miabefinance.domain.Client;
import com.memoire.miabefinance.domain.Pret;
import com.memoire.miabefinance.domain.enumeration.StatutPret;
import com.memoire.miabefinance.repository.PretRepository;
import com.memoire.miabefinance.repository.search.PretSearchRepository;
import com.memoire.miabefinance.service.PretService;
import com.memoire.miabefinance.service.dto.PretDTO;
import com.memoire.miabefinance.service.mapper.PretMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.assertj.core.util.IterableUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.util.Streamable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link PretResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class PretResourceIT {

    private static final BigDecimal DEFAULT_MONTANT = new BigDecimal(1);
    private static final BigDecimal UPDATED_MONTANT = new BigDecimal(2);
    private static final BigDecimal SMALLER_MONTANT = new BigDecimal(1 - 1);

    private static final LocalDate DEFAULT_DATEDEMANDE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATEDEMANDE = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_DATEDEMANDE = LocalDate.ofEpochDay(-1L);

    private static final LocalDate DEFAULT_DATE_APPROVAL = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATE_APPROVAL = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_DATE_APPROVAL = LocalDate.ofEpochDay(-1L);

    private static final BigDecimal DEFAULT_TAUX_INTERET = new BigDecimal(1);
    private static final BigDecimal UPDATED_TAUX_INTERET = new BigDecimal(2);
    private static final BigDecimal SMALLER_TAUX_INTERET = new BigDecimal(1 - 1);

    private static final Integer DEFAULT_DUREE = 1;
    private static final Integer UPDATED_DUREE = 2;
    private static final Integer SMALLER_DUREE = 1 - 1;

    private static final String DEFAULT_RAISON = "AAAAAAAAAA";
    private static final String UPDATED_RAISON = "BBBBBBBBBB";

    private static final String DEFAULT_GARANTIES = "AAAAAAAAAA";
    private static final String UPDATED_GARANTIES = "BBBBBBBBBB";

    private static final StatutPret DEFAULT_STATUT = StatutPret.EN_ATTENTE;
    private static final StatutPret UPDATED_STATUT = StatutPret.APPROUVE;

    private static final String DEFAULT_REFERENCE = "PRET-710";
    private static final String UPDATED_REFERENCE = "PRET-008773";

    private static final String ENTITY_API_URL = "/api/prets";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/prets/_search";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private PretRepository pretRepository;

    @Mock
    private PretRepository pretRepositoryMock;

    @Autowired
    private PretMapper pretMapper;

    @Mock
    private PretService pretServiceMock;

    @Autowired
    private PretSearchRepository pretSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restPretMockMvc;

    private Pret pret;

    private Pret insertedPret;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Pret createEntity(EntityManager em) {
        Pret pret = new Pret()
            .montant(DEFAULT_MONTANT)
            .datedemande(DEFAULT_DATEDEMANDE)
            .dateApproval(DEFAULT_DATE_APPROVAL)
            .tauxInteret(DEFAULT_TAUX_INTERET)
            .duree(DEFAULT_DUREE)
            .raison(DEFAULT_RAISON)
            .garanties(DEFAULT_GARANTIES)
            .statut(DEFAULT_STATUT)
            .reference(DEFAULT_REFERENCE);
        // Add required entity
        Client client;
        if (TestUtil.findAll(em, Client.class).isEmpty()) {
            client = ClientResourceIT.createEntity(em);
            em.persist(client);
            em.flush();
        } else {
            client = TestUtil.findAll(em, Client.class).get(0);
        }
        pret.setClient(client);
        // Add required entity
        Agent agent;
        if (TestUtil.findAll(em, Agent.class).isEmpty()) {
            agent = AgentResourceIT.createEntity(em);
            em.persist(agent);
            em.flush();
        } else {
            agent = TestUtil.findAll(em, Agent.class).get(0);
        }
        pret.setAgent(agent);
        return pret;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Pret createUpdatedEntity(EntityManager em) {
        Pret updatedPret = new Pret()
            .montant(UPDATED_MONTANT)
            .datedemande(UPDATED_DATEDEMANDE)
            .dateApproval(UPDATED_DATE_APPROVAL)
            .tauxInteret(UPDATED_TAUX_INTERET)
            .duree(UPDATED_DUREE)
            .raison(UPDATED_RAISON)
            .garanties(UPDATED_GARANTIES)
            .statut(UPDATED_STATUT)
            .reference(UPDATED_REFERENCE);
        // Add required entity
        Client client;
        if (TestUtil.findAll(em, Client.class).isEmpty()) {
            client = ClientResourceIT.createUpdatedEntity(em);
            em.persist(client);
            em.flush();
        } else {
            client = TestUtil.findAll(em, Client.class).get(0);
        }
        updatedPret.setClient(client);
        // Add required entity
        Agent agent;
        if (TestUtil.findAll(em, Agent.class).isEmpty()) {
            agent = AgentResourceIT.createUpdatedEntity(em);
            em.persist(agent);
            em.flush();
        } else {
            agent = TestUtil.findAll(em, Agent.class).get(0);
        }
        updatedPret.setAgent(agent);
        return updatedPret;
    }

    @BeforeEach
    void initTest() {
        pret = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedPret != null) {
            pretRepository.delete(insertedPret);
            pretSearchRepository.delete(insertedPret);
            insertedPret = null;
        }
    }

    @Test
    @Transactional
    void createPret() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pretSearchRepository.findAll());
        // Create the Pret
        PretDTO pretDTO = pretMapper.toDto(pret);
        var returnedPretDTO = om.readValue(
            restPretMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pretDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            PretDTO.class
        );

        // Validate the Pret in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedPret = pretMapper.toEntity(returnedPretDTO);
        assertPretUpdatableFieldsEquals(returnedPret, getPersistedPret(returnedPret));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(pretSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedPret = returnedPret;
    }

    @Test
    @Transactional
    void createPretWithExistingId() throws Exception {
        // Create the Pret with an existing ID
        pret.setId(1L);
        PretDTO pretDTO = pretMapper.toDto(pret);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pretSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restPretMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pretDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Pret in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pretSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkMontantIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pretSearchRepository.findAll());
        // set the field null
        pret.setMontant(null);

        // Create the Pret, which fails.
        PretDTO pretDTO = pretMapper.toDto(pret);

        restPretMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pretDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pretSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDatedemandeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pretSearchRepository.findAll());
        // set the field null
        pret.setDatedemande(null);

        // Create the Pret, which fails.
        PretDTO pretDTO = pretMapper.toDto(pret);

        restPretMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pretDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pretSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDateApprovalIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pretSearchRepository.findAll());
        // set the field null
        pret.setDateApproval(null);

        // Create the Pret, which fails.
        PretDTO pretDTO = pretMapper.toDto(pret);

        restPretMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pretDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pretSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkTauxInteretIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pretSearchRepository.findAll());
        // set the field null
        pret.setTauxInteret(null);

        // Create the Pret, which fails.
        PretDTO pretDTO = pretMapper.toDto(pret);

        restPretMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pretDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pretSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDureeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pretSearchRepository.findAll());
        // set the field null
        pret.setDuree(null);

        // Create the Pret, which fails.
        PretDTO pretDTO = pretMapper.toDto(pret);

        restPretMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pretDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pretSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkRaisonIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pretSearchRepository.findAll());
        // set the field null
        pret.setRaison(null);

        // Create the Pret, which fails.
        PretDTO pretDTO = pretMapper.toDto(pret);

        restPretMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pretDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pretSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkGarantiesIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pretSearchRepository.findAll());
        // set the field null
        pret.setGaranties(null);

        // Create the Pret, which fails.
        PretDTO pretDTO = pretMapper.toDto(pret);

        restPretMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pretDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pretSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkStatutIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pretSearchRepository.findAll());
        // set the field null
        pret.setStatut(null);

        // Create the Pret, which fails.
        PretDTO pretDTO = pretMapper.toDto(pret);

        restPretMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pretDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pretSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkReferenceIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pretSearchRepository.findAll());
        // set the field null
        pret.setReference(null);

        // Create the Pret, which fails.
        PretDTO pretDTO = pretMapper.toDto(pret);

        restPretMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pretDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pretSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllPrets() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList
        restPretMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(pret.getId().intValue())))
            .andExpect(jsonPath("$.[*].montant").value(hasItem(sameNumber(DEFAULT_MONTANT))))
            .andExpect(jsonPath("$.[*].datedemande").value(hasItem(DEFAULT_DATEDEMANDE.toString())))
            .andExpect(jsonPath("$.[*].dateApproval").value(hasItem(DEFAULT_DATE_APPROVAL.toString())))
            .andExpect(jsonPath("$.[*].tauxInteret").value(hasItem(sameNumber(DEFAULT_TAUX_INTERET))))
            .andExpect(jsonPath("$.[*].duree").value(hasItem(DEFAULT_DUREE)))
            .andExpect(jsonPath("$.[*].raison").value(hasItem(DEFAULT_RAISON)))
            .andExpect(jsonPath("$.[*].garanties").value(hasItem(DEFAULT_GARANTIES)))
            .andExpect(jsonPath("$.[*].statut").value(hasItem(DEFAULT_STATUT.toString())))
            .andExpect(jsonPath("$.[*].reference").value(hasItem(DEFAULT_REFERENCE)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllPretsWithEagerRelationshipsIsEnabled() throws Exception {
        when(pretServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restPretMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(pretServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllPretsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(pretServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restPretMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(pretRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getPret() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get the pret
        restPretMockMvc
            .perform(get(ENTITY_API_URL_ID, pret.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(pret.getId().intValue()))
            .andExpect(jsonPath("$.montant").value(sameNumber(DEFAULT_MONTANT)))
            .andExpect(jsonPath("$.datedemande").value(DEFAULT_DATEDEMANDE.toString()))
            .andExpect(jsonPath("$.dateApproval").value(DEFAULT_DATE_APPROVAL.toString()))
            .andExpect(jsonPath("$.tauxInteret").value(sameNumber(DEFAULT_TAUX_INTERET)))
            .andExpect(jsonPath("$.duree").value(DEFAULT_DUREE))
            .andExpect(jsonPath("$.raison").value(DEFAULT_RAISON))
            .andExpect(jsonPath("$.garanties").value(DEFAULT_GARANTIES))
            .andExpect(jsonPath("$.statut").value(DEFAULT_STATUT.toString()))
            .andExpect(jsonPath("$.reference").value(DEFAULT_REFERENCE));
    }

    @Test
    @Transactional
    void getPretsByIdFiltering() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        Long id = pret.getId();

        defaultPretFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultPretFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultPretFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllPretsByMontantIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where montant equals to
        defaultPretFiltering("montant.equals=" + DEFAULT_MONTANT, "montant.equals=" + UPDATED_MONTANT);
    }

    @Test
    @Transactional
    void getAllPretsByMontantIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where montant in
        defaultPretFiltering("montant.in=" + DEFAULT_MONTANT + "," + UPDATED_MONTANT, "montant.in=" + UPDATED_MONTANT);
    }

    @Test
    @Transactional
    void getAllPretsByMontantIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where montant is not null
        defaultPretFiltering("montant.specified=true", "montant.specified=false");
    }

    @Test
    @Transactional
    void getAllPretsByMontantIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where montant is greater than or equal to
        defaultPretFiltering("montant.greaterThanOrEqual=" + DEFAULT_MONTANT, "montant.greaterThanOrEqual=" + UPDATED_MONTANT);
    }

    @Test
    @Transactional
    void getAllPretsByMontantIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where montant is less than or equal to
        defaultPretFiltering("montant.lessThanOrEqual=" + DEFAULT_MONTANT, "montant.lessThanOrEqual=" + SMALLER_MONTANT);
    }

    @Test
    @Transactional
    void getAllPretsByMontantIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where montant is less than
        defaultPretFiltering("montant.lessThan=" + UPDATED_MONTANT, "montant.lessThan=" + DEFAULT_MONTANT);
    }

    @Test
    @Transactional
    void getAllPretsByMontantIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where montant is greater than
        defaultPretFiltering("montant.greaterThan=" + SMALLER_MONTANT, "montant.greaterThan=" + DEFAULT_MONTANT);
    }

    @Test
    @Transactional
    void getAllPretsByDatedemandeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where datedemande equals to
        defaultPretFiltering("datedemande.equals=" + DEFAULT_DATEDEMANDE, "datedemande.equals=" + UPDATED_DATEDEMANDE);
    }

    @Test
    @Transactional
    void getAllPretsByDatedemandeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where datedemande in
        defaultPretFiltering("datedemande.in=" + DEFAULT_DATEDEMANDE + "," + UPDATED_DATEDEMANDE, "datedemande.in=" + UPDATED_DATEDEMANDE);
    }

    @Test
    @Transactional
    void getAllPretsByDatedemandeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where datedemande is not null
        defaultPretFiltering("datedemande.specified=true", "datedemande.specified=false");
    }

    @Test
    @Transactional
    void getAllPretsByDatedemandeIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where datedemande is greater than or equal to
        defaultPretFiltering(
            "datedemande.greaterThanOrEqual=" + DEFAULT_DATEDEMANDE,
            "datedemande.greaterThanOrEqual=" + UPDATED_DATEDEMANDE
        );
    }

    @Test
    @Transactional
    void getAllPretsByDatedemandeIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where datedemande is less than or equal to
        defaultPretFiltering("datedemande.lessThanOrEqual=" + DEFAULT_DATEDEMANDE, "datedemande.lessThanOrEqual=" + SMALLER_DATEDEMANDE);
    }

    @Test
    @Transactional
    void getAllPretsByDatedemandeIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where datedemande is less than
        defaultPretFiltering("datedemande.lessThan=" + UPDATED_DATEDEMANDE, "datedemande.lessThan=" + DEFAULT_DATEDEMANDE);
    }

    @Test
    @Transactional
    void getAllPretsByDatedemandeIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where datedemande is greater than
        defaultPretFiltering("datedemande.greaterThan=" + SMALLER_DATEDEMANDE, "datedemande.greaterThan=" + DEFAULT_DATEDEMANDE);
    }

    @Test
    @Transactional
    void getAllPretsByDateApprovalIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where dateApproval equals to
        defaultPretFiltering("dateApproval.equals=" + DEFAULT_DATE_APPROVAL, "dateApproval.equals=" + UPDATED_DATE_APPROVAL);
    }

    @Test
    @Transactional
    void getAllPretsByDateApprovalIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where dateApproval in
        defaultPretFiltering(
            "dateApproval.in=" + DEFAULT_DATE_APPROVAL + "," + UPDATED_DATE_APPROVAL,
            "dateApproval.in=" + UPDATED_DATE_APPROVAL
        );
    }

    @Test
    @Transactional
    void getAllPretsByDateApprovalIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where dateApproval is not null
        defaultPretFiltering("dateApproval.specified=true", "dateApproval.specified=false");
    }

    @Test
    @Transactional
    void getAllPretsByDateApprovalIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where dateApproval is greater than or equal to
        defaultPretFiltering(
            "dateApproval.greaterThanOrEqual=" + DEFAULT_DATE_APPROVAL,
            "dateApproval.greaterThanOrEqual=" + UPDATED_DATE_APPROVAL
        );
    }

    @Test
    @Transactional
    void getAllPretsByDateApprovalIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where dateApproval is less than or equal to
        defaultPretFiltering(
            "dateApproval.lessThanOrEqual=" + DEFAULT_DATE_APPROVAL,
            "dateApproval.lessThanOrEqual=" + SMALLER_DATE_APPROVAL
        );
    }

    @Test
    @Transactional
    void getAllPretsByDateApprovalIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where dateApproval is less than
        defaultPretFiltering("dateApproval.lessThan=" + UPDATED_DATE_APPROVAL, "dateApproval.lessThan=" + DEFAULT_DATE_APPROVAL);
    }

    @Test
    @Transactional
    void getAllPretsByDateApprovalIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where dateApproval is greater than
        defaultPretFiltering("dateApproval.greaterThan=" + SMALLER_DATE_APPROVAL, "dateApproval.greaterThan=" + DEFAULT_DATE_APPROVAL);
    }

    @Test
    @Transactional
    void getAllPretsByTauxInteretIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where tauxInteret equals to
        defaultPretFiltering("tauxInteret.equals=" + DEFAULT_TAUX_INTERET, "tauxInteret.equals=" + UPDATED_TAUX_INTERET);
    }

    @Test
    @Transactional
    void getAllPretsByTauxInteretIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where tauxInteret in
        defaultPretFiltering(
            "tauxInteret.in=" + DEFAULT_TAUX_INTERET + "," + UPDATED_TAUX_INTERET,
            "tauxInteret.in=" + UPDATED_TAUX_INTERET
        );
    }

    @Test
    @Transactional
    void getAllPretsByTauxInteretIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where tauxInteret is not null
        defaultPretFiltering("tauxInteret.specified=true", "tauxInteret.specified=false");
    }

    @Test
    @Transactional
    void getAllPretsByTauxInteretIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where tauxInteret is greater than or equal to
        defaultPretFiltering(
            "tauxInteret.greaterThanOrEqual=" + DEFAULT_TAUX_INTERET,
            "tauxInteret.greaterThanOrEqual=" + UPDATED_TAUX_INTERET
        );
    }

    @Test
    @Transactional
    void getAllPretsByTauxInteretIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where tauxInteret is less than or equal to
        defaultPretFiltering("tauxInteret.lessThanOrEqual=" + DEFAULT_TAUX_INTERET, "tauxInteret.lessThanOrEqual=" + SMALLER_TAUX_INTERET);
    }

    @Test
    @Transactional
    void getAllPretsByTauxInteretIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where tauxInteret is less than
        defaultPretFiltering("tauxInteret.lessThan=" + UPDATED_TAUX_INTERET, "tauxInteret.lessThan=" + DEFAULT_TAUX_INTERET);
    }

    @Test
    @Transactional
    void getAllPretsByTauxInteretIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where tauxInteret is greater than
        defaultPretFiltering("tauxInteret.greaterThan=" + SMALLER_TAUX_INTERET, "tauxInteret.greaterThan=" + DEFAULT_TAUX_INTERET);
    }

    @Test
    @Transactional
    void getAllPretsByDureeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where duree equals to
        defaultPretFiltering("duree.equals=" + DEFAULT_DUREE, "duree.equals=" + UPDATED_DUREE);
    }

    @Test
    @Transactional
    void getAllPretsByDureeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where duree in
        defaultPretFiltering("duree.in=" + DEFAULT_DUREE + "," + UPDATED_DUREE, "duree.in=" + UPDATED_DUREE);
    }

    @Test
    @Transactional
    void getAllPretsByDureeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where duree is not null
        defaultPretFiltering("duree.specified=true", "duree.specified=false");
    }

    @Test
    @Transactional
    void getAllPretsByDureeIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where duree is greater than or equal to
        defaultPretFiltering("duree.greaterThanOrEqual=" + DEFAULT_DUREE, "duree.greaterThanOrEqual=" + UPDATED_DUREE);
    }

    @Test
    @Transactional
    void getAllPretsByDureeIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where duree is less than or equal to
        defaultPretFiltering("duree.lessThanOrEqual=" + DEFAULT_DUREE, "duree.lessThanOrEqual=" + SMALLER_DUREE);
    }

    @Test
    @Transactional
    void getAllPretsByDureeIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where duree is less than
        defaultPretFiltering("duree.lessThan=" + UPDATED_DUREE, "duree.lessThan=" + DEFAULT_DUREE);
    }

    @Test
    @Transactional
    void getAllPretsByDureeIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where duree is greater than
        defaultPretFiltering("duree.greaterThan=" + SMALLER_DUREE, "duree.greaterThan=" + DEFAULT_DUREE);
    }

    @Test
    @Transactional
    void getAllPretsByRaisonIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where raison equals to
        defaultPretFiltering("raison.equals=" + DEFAULT_RAISON, "raison.equals=" + UPDATED_RAISON);
    }

    @Test
    @Transactional
    void getAllPretsByRaisonIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where raison in
        defaultPretFiltering("raison.in=" + DEFAULT_RAISON + "," + UPDATED_RAISON, "raison.in=" + UPDATED_RAISON);
    }

    @Test
    @Transactional
    void getAllPretsByRaisonIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where raison is not null
        defaultPretFiltering("raison.specified=true", "raison.specified=false");
    }

    @Test
    @Transactional
    void getAllPretsByRaisonContainsSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where raison contains
        defaultPretFiltering("raison.contains=" + DEFAULT_RAISON, "raison.contains=" + UPDATED_RAISON);
    }

    @Test
    @Transactional
    void getAllPretsByRaisonNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where raison does not contain
        defaultPretFiltering("raison.doesNotContain=" + UPDATED_RAISON, "raison.doesNotContain=" + DEFAULT_RAISON);
    }

    @Test
    @Transactional
    void getAllPretsByGarantiesIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where garanties equals to
        defaultPretFiltering("garanties.equals=" + DEFAULT_GARANTIES, "garanties.equals=" + UPDATED_GARANTIES);
    }

    @Test
    @Transactional
    void getAllPretsByGarantiesIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where garanties in
        defaultPretFiltering("garanties.in=" + DEFAULT_GARANTIES + "," + UPDATED_GARANTIES, "garanties.in=" + UPDATED_GARANTIES);
    }

    @Test
    @Transactional
    void getAllPretsByGarantiesIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where garanties is not null
        defaultPretFiltering("garanties.specified=true", "garanties.specified=false");
    }

    @Test
    @Transactional
    void getAllPretsByGarantiesContainsSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where garanties contains
        defaultPretFiltering("garanties.contains=" + DEFAULT_GARANTIES, "garanties.contains=" + UPDATED_GARANTIES);
    }

    @Test
    @Transactional
    void getAllPretsByGarantiesNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where garanties does not contain
        defaultPretFiltering("garanties.doesNotContain=" + UPDATED_GARANTIES, "garanties.doesNotContain=" + DEFAULT_GARANTIES);
    }

    @Test
    @Transactional
    void getAllPretsByStatutIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where statut equals to
        defaultPretFiltering("statut.equals=" + DEFAULT_STATUT, "statut.equals=" + UPDATED_STATUT);
    }

    @Test
    @Transactional
    void getAllPretsByStatutIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where statut in
        defaultPretFiltering("statut.in=" + DEFAULT_STATUT + "," + UPDATED_STATUT, "statut.in=" + UPDATED_STATUT);
    }

    @Test
    @Transactional
    void getAllPretsByStatutIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where statut is not null
        defaultPretFiltering("statut.specified=true", "statut.specified=false");
    }

    @Test
    @Transactional
    void getAllPretsByReferenceIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where reference equals to
        defaultPretFiltering("reference.equals=" + DEFAULT_REFERENCE, "reference.equals=" + UPDATED_REFERENCE);
    }

    @Test
    @Transactional
    void getAllPretsByReferenceIsInShouldWork() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where reference in
        defaultPretFiltering("reference.in=" + DEFAULT_REFERENCE + "," + UPDATED_REFERENCE, "reference.in=" + UPDATED_REFERENCE);
    }

    @Test
    @Transactional
    void getAllPretsByReferenceIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where reference is not null
        defaultPretFiltering("reference.specified=true", "reference.specified=false");
    }

    @Test
    @Transactional
    void getAllPretsByReferenceContainsSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where reference contains
        defaultPretFiltering("reference.contains=" + DEFAULT_REFERENCE, "reference.contains=" + UPDATED_REFERENCE);
    }

    @Test
    @Transactional
    void getAllPretsByReferenceNotContainsSomething() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        // Get all the pretList where reference does not contain
        defaultPretFiltering("reference.doesNotContain=" + UPDATED_REFERENCE, "reference.doesNotContain=" + DEFAULT_REFERENCE);
    }

    @Test
    @Transactional
    void getAllPretsByClientIsEqualToSomething() throws Exception {
        Client client;
        if (TestUtil.findAll(em, Client.class).isEmpty()) {
            pretRepository.saveAndFlush(pret);
            client = ClientResourceIT.createEntity(em);
        } else {
            client = TestUtil.findAll(em, Client.class).get(0);
        }
        em.persist(client);
        em.flush();
        pret.setClient(client);
        pretRepository.saveAndFlush(pret);
        Long clientId = client.getId();
        // Get all the pretList where client equals to clientId
        defaultPretShouldBeFound("clientId.equals=" + clientId);

        // Get all the pretList where client equals to (clientId + 1)
        defaultPretShouldNotBeFound("clientId.equals=" + (clientId + 1));
    }

    @Test
    @Transactional
    void getAllPretsByAgentIsEqualToSomething() throws Exception {
        Agent agent;
        if (TestUtil.findAll(em, Agent.class).isEmpty()) {
            pretRepository.saveAndFlush(pret);
            agent = AgentResourceIT.createEntity(em);
        } else {
            agent = TestUtil.findAll(em, Agent.class).get(0);
        }
        em.persist(agent);
        em.flush();
        pret.setAgent(agent);
        pretRepository.saveAndFlush(pret);
        Long agentId = agent.getId();
        // Get all the pretList where agent equals to agentId
        defaultPretShouldBeFound("agentId.equals=" + agentId);

        // Get all the pretList where agent equals to (agentId + 1)
        defaultPretShouldNotBeFound("agentId.equals=" + (agentId + 1));
    }

    private void defaultPretFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultPretShouldBeFound(shouldBeFound);
        defaultPretShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultPretShouldBeFound(String filter) throws Exception {
        restPretMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(pret.getId().intValue())))
            .andExpect(jsonPath("$.[*].montant").value(hasItem(sameNumber(DEFAULT_MONTANT))))
            .andExpect(jsonPath("$.[*].datedemande").value(hasItem(DEFAULT_DATEDEMANDE.toString())))
            .andExpect(jsonPath("$.[*].dateApproval").value(hasItem(DEFAULT_DATE_APPROVAL.toString())))
            .andExpect(jsonPath("$.[*].tauxInteret").value(hasItem(sameNumber(DEFAULT_TAUX_INTERET))))
            .andExpect(jsonPath("$.[*].duree").value(hasItem(DEFAULT_DUREE)))
            .andExpect(jsonPath("$.[*].raison").value(hasItem(DEFAULT_RAISON)))
            .andExpect(jsonPath("$.[*].garanties").value(hasItem(DEFAULT_GARANTIES)))
            .andExpect(jsonPath("$.[*].statut").value(hasItem(DEFAULT_STATUT.toString())))
            .andExpect(jsonPath("$.[*].reference").value(hasItem(DEFAULT_REFERENCE)));

        // Check, that the count call also returns 1
        restPretMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultPretShouldNotBeFound(String filter) throws Exception {
        restPretMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restPretMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingPret() throws Exception {
        // Get the pret
        restPretMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingPret() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        pretSearchRepository.save(pret);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pretSearchRepository.findAll());

        // Update the pret
        Pret updatedPret = pretRepository.findById(pret.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedPret are not directly saved in db
        em.detach(updatedPret);
        updatedPret
            .montant(UPDATED_MONTANT)
            .datedemande(UPDATED_DATEDEMANDE)
            .dateApproval(UPDATED_DATE_APPROVAL)
            .tauxInteret(UPDATED_TAUX_INTERET)
            .duree(UPDATED_DUREE)
            .raison(UPDATED_RAISON)
            .garanties(UPDATED_GARANTIES)
            .statut(UPDATED_STATUT)
            .reference(UPDATED_REFERENCE);
        PretDTO pretDTO = pretMapper.toDto(updatedPret);

        restPretMockMvc
            .perform(put(ENTITY_API_URL_ID, pretDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pretDTO)))
            .andExpect(status().isOk());

        // Validate the Pret in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedPretToMatchAllProperties(updatedPret);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(pretSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Pret> pretSearchList = Streamable.of(pretSearchRepository.findAll()).toList();
                Pret testPretSearch = pretSearchList.get(searchDatabaseSizeAfter - 1);

                assertPretAllPropertiesEquals(testPretSearch, updatedPret);
            });
    }

    @Test
    @Transactional
    void putNonExistingPret() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pretSearchRepository.findAll());
        pret.setId(longCount.incrementAndGet());

        // Create the Pret
        PretDTO pretDTO = pretMapper.toDto(pret);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPretMockMvc
            .perform(put(ENTITY_API_URL_ID, pretDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pretDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Pret in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pretSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchPret() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pretSearchRepository.findAll());
        pret.setId(longCount.incrementAndGet());

        // Create the Pret
        PretDTO pretDTO = pretMapper.toDto(pret);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPretMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(pretDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Pret in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pretSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamPret() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pretSearchRepository.findAll());
        pret.setId(longCount.incrementAndGet());

        // Create the Pret
        PretDTO pretDTO = pretMapper.toDto(pret);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPretMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pretDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Pret in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pretSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdatePretWithPatch() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the pret using partial update
        Pret partialUpdatedPret = new Pret();
        partialUpdatedPret.setId(pret.getId());

        partialUpdatedPret.montant(UPDATED_MONTANT).raison(UPDATED_RAISON).reference(UPDATED_REFERENCE);

        restPretMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPret.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPret))
            )
            .andExpect(status().isOk());

        // Validate the Pret in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPretUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedPret, pret), getPersistedPret(pret));
    }

    @Test
    @Transactional
    void fullUpdatePretWithPatch() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the pret using partial update
        Pret partialUpdatedPret = new Pret();
        partialUpdatedPret.setId(pret.getId());

        partialUpdatedPret
            .montant(UPDATED_MONTANT)
            .datedemande(UPDATED_DATEDEMANDE)
            .dateApproval(UPDATED_DATE_APPROVAL)
            .tauxInteret(UPDATED_TAUX_INTERET)
            .duree(UPDATED_DUREE)
            .raison(UPDATED_RAISON)
            .garanties(UPDATED_GARANTIES)
            .statut(UPDATED_STATUT)
            .reference(UPDATED_REFERENCE);

        restPretMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPret.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPret))
            )
            .andExpect(status().isOk());

        // Validate the Pret in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPretUpdatableFieldsEquals(partialUpdatedPret, getPersistedPret(partialUpdatedPret));
    }

    @Test
    @Transactional
    void patchNonExistingPret() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pretSearchRepository.findAll());
        pret.setId(longCount.incrementAndGet());

        // Create the Pret
        PretDTO pretDTO = pretMapper.toDto(pret);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPretMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, pretDTO.getId()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(pretDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Pret in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pretSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchPret() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pretSearchRepository.findAll());
        pret.setId(longCount.incrementAndGet());

        // Create the Pret
        PretDTO pretDTO = pretMapper.toDto(pret);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPretMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(pretDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Pret in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pretSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamPret() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pretSearchRepository.findAll());
        pret.setId(longCount.incrementAndGet());

        // Create the Pret
        PretDTO pretDTO = pretMapper.toDto(pret);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPretMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(pretDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Pret in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pretSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deletePret() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);
        pretRepository.save(pret);
        pretSearchRepository.save(pret);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(pretSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the pret
        restPretMockMvc
            .perform(delete(ENTITY_API_URL_ID, pret.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(pretSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchPret() throws Exception {
        // Initialize the database
        insertedPret = pretRepository.saveAndFlush(pret);
        pretSearchRepository.save(pret);

        // Search the pret
        restPretMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + pret.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(pret.getId().intValue())))
            .andExpect(jsonPath("$.[*].montant").value(hasItem(sameNumber(DEFAULT_MONTANT))))
            .andExpect(jsonPath("$.[*].datedemande").value(hasItem(DEFAULT_DATEDEMANDE.toString())))
            .andExpect(jsonPath("$.[*].dateApproval").value(hasItem(DEFAULT_DATE_APPROVAL.toString())))
            .andExpect(jsonPath("$.[*].tauxInteret").value(hasItem(sameNumber(DEFAULT_TAUX_INTERET))))
            .andExpect(jsonPath("$.[*].duree").value(hasItem(DEFAULT_DUREE)))
            .andExpect(jsonPath("$.[*].raison").value(hasItem(DEFAULT_RAISON)))
            .andExpect(jsonPath("$.[*].garanties").value(hasItem(DEFAULT_GARANTIES)))
            .andExpect(jsonPath("$.[*].statut").value(hasItem(DEFAULT_STATUT.toString())))
            .andExpect(jsonPath("$.[*].reference").value(hasItem(DEFAULT_REFERENCE)));
    }

    protected long getRepositoryCount() {
        return pretRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected Pret getPersistedPret(Pret pret) {
        return pretRepository.findById(pret.getId()).orElseThrow();
    }

    protected void assertPersistedPretToMatchAllProperties(Pret expectedPret) {
        assertPretAllPropertiesEquals(expectedPret, getPersistedPret(expectedPret));
    }

    protected void assertPersistedPretToMatchUpdatableProperties(Pret expectedPret) {
        assertPretAllUpdatablePropertiesEquals(expectedPret, getPersistedPret(expectedPret));
    }
}
