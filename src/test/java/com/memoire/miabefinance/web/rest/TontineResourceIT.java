package com.memoire.miabefinance.web.rest;

import static com.memoire.miabefinance.domain.TontineAsserts.*;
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
import com.memoire.miabefinance.domain.Agence;
import com.memoire.miabefinance.domain.Client;
import com.memoire.miabefinance.domain.Tontine;
import com.memoire.miabefinance.domain.enumeration.Frequence;
import com.memoire.miabefinance.domain.enumeration.StatutTontine;
import com.memoire.miabefinance.repository.TontineRepository;
import com.memoire.miabefinance.repository.search.TontineSearchRepository;
import com.memoire.miabefinance.service.TontineService;
import com.memoire.miabefinance.service.dto.TontineDTO;
import com.memoire.miabefinance.service.mapper.TontineMapper;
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
 * Integration tests for the {@link TontineResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class TontineResourceIT {

    private static final String DEFAULT_CODE_TONTINE = "TONT-0752-UF";
    private static final String UPDATED_CODE_TONTINE = "TONT-7479-YJ";

    private static final String DEFAULT_NOM = "AAAAAAAAAA";
    private static final String UPDATED_NOM = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_MONTANT_COTISATION = new BigDecimal(1);
    private static final BigDecimal UPDATED_MONTANT_COTISATION = new BigDecimal(2);
    private static final BigDecimal SMALLER_MONTANT_COTISATION = new BigDecimal(1 - 1);

    private static final Frequence DEFAULT_FREQUENCE = Frequence.HEBDOMADAIRE;
    private static final Frequence UPDATED_FREQUENCE = Frequence.MENSUEL;

    private static final LocalDate DEFAULT_DATE_DEBUT = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATE_DEBUT = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_DATE_DEBUT = LocalDate.ofEpochDay(-1L);

    private static final LocalDate DEFAULT_DATE_FIN = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATE_FIN = LocalDate.now(ZoneId.systemDefault());
    private static final LocalDate SMALLER_DATE_FIN = LocalDate.ofEpochDay(-1L);

    private static final StatutTontine DEFAULT_STATUT = StatutTontine.ACTIVE;
    private static final StatutTontine UPDATED_STATUT = StatutTontine.TERMINE;

    private static final String ENTITY_API_URL = "/api/tontines";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/tontines/_search";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private TontineRepository tontineRepository;

    @Mock
    private TontineRepository tontineRepositoryMock;

    @Autowired
    private TontineMapper tontineMapper;

    @Mock
    private TontineService tontineServiceMock;

    @Autowired
    private TontineSearchRepository tontineSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restTontineMockMvc;

    private Tontine tontine;

    private Tontine insertedTontine;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Tontine createEntity(EntityManager em) {
        Tontine tontine = new Tontine()
            .codeTontine(DEFAULT_CODE_TONTINE)
            .nom(DEFAULT_NOM)
            .description(DEFAULT_DESCRIPTION)
            .montantCotisation(DEFAULT_MONTANT_COTISATION)
            .frequence(DEFAULT_FREQUENCE)
            .dateDebut(DEFAULT_DATE_DEBUT)
            .dateFin(DEFAULT_DATE_FIN)
            .statut(DEFAULT_STATUT);
        // Add required entity
        Agence agence;
        if (TestUtil.findAll(em, Agence.class).isEmpty()) {
            agence = AgenceResourceIT.createEntity();
            em.persist(agence);
            em.flush();
        } else {
            agence = TestUtil.findAll(em, Agence.class).get(0);
        }
        tontine.setAgence(agence);
        return tontine;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Tontine createUpdatedEntity(EntityManager em) {
        Tontine updatedTontine = new Tontine()
            .codeTontine(UPDATED_CODE_TONTINE)
            .nom(UPDATED_NOM)
            .description(UPDATED_DESCRIPTION)
            .montantCotisation(UPDATED_MONTANT_COTISATION)
            .frequence(UPDATED_FREQUENCE)
            .dateDebut(UPDATED_DATE_DEBUT)
            .dateFin(UPDATED_DATE_FIN)
            .statut(UPDATED_STATUT);
        // Add required entity
        Agence agence;
        if (TestUtil.findAll(em, Agence.class).isEmpty()) {
            agence = AgenceResourceIT.createUpdatedEntity();
            em.persist(agence);
            em.flush();
        } else {
            agence = TestUtil.findAll(em, Agence.class).get(0);
        }
        updatedTontine.setAgence(agence);
        return updatedTontine;
    }

    @BeforeEach
    void initTest() {
        tontine = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedTontine != null) {
            tontineRepository.delete(insertedTontine);
            tontineSearchRepository.delete(insertedTontine);
            insertedTontine = null;
        }
    }

    @Test
    @Transactional
    void createTontine() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        // Create the Tontine
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);
        var returnedTontineDTO = om.readValue(
            restTontineMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            TontineDTO.class
        );

        // Validate the Tontine in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedTontine = tontineMapper.toEntity(returnedTontineDTO);
        assertTontineUpdatableFieldsEquals(returnedTontine, getPersistedTontine(returnedTontine));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(tontineSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedTontine = returnedTontine;
    }

    @Test
    @Transactional
    void createTontineWithExistingId() throws Exception {
        // Create the Tontine with an existing ID
        tontine.setId(1L);
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(tontineSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restTontineMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Tontine in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCodeTontineIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        // set the field null
        tontine.setCodeTontine(null);

        // Create the Tontine, which fails.
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        restTontineMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        // set the field null
        tontine.setNom(null);

        // Create the Tontine, which fails.
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        restTontineMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDescriptionIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        // set the field null
        tontine.setDescription(null);

        // Create the Tontine, which fails.
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        restTontineMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkMontantCotisationIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        // set the field null
        tontine.setMontantCotisation(null);

        // Create the Tontine, which fails.
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        restTontineMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkFrequenceIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        // set the field null
        tontine.setFrequence(null);

        // Create the Tontine, which fails.
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        restTontineMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDateDebutIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        // set the field null
        tontine.setDateDebut(null);

        // Create the Tontine, which fails.
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        restTontineMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkDateFinIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        // set the field null
        tontine.setDateFin(null);

        // Create the Tontine, which fails.
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        restTontineMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkStatutIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        // set the field null
        tontine.setStatut(null);

        // Create the Tontine, which fails.
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        restTontineMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllTontines() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList
        restTontineMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(tontine.getId().intValue())))
            .andExpect(jsonPath("$.[*].codeTontine").value(hasItem(DEFAULT_CODE_TONTINE)))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].montantCotisation").value(hasItem(sameNumber(DEFAULT_MONTANT_COTISATION))))
            .andExpect(jsonPath("$.[*].frequence").value(hasItem(DEFAULT_FREQUENCE.toString())))
            .andExpect(jsonPath("$.[*].dateDebut").value(hasItem(DEFAULT_DATE_DEBUT.toString())))
            .andExpect(jsonPath("$.[*].dateFin").value(hasItem(DEFAULT_DATE_FIN.toString())))
            .andExpect(jsonPath("$.[*].statut").value(hasItem(DEFAULT_STATUT.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTontinesWithEagerRelationshipsIsEnabled() throws Exception {
        when(tontineServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTontineMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(tontineServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTontinesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(tontineServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTontineMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(tontineRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getTontine() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get the tontine
        restTontineMockMvc
            .perform(get(ENTITY_API_URL_ID, tontine.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(tontine.getId().intValue()))
            .andExpect(jsonPath("$.codeTontine").value(DEFAULT_CODE_TONTINE))
            .andExpect(jsonPath("$.nom").value(DEFAULT_NOM))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.montantCotisation").value(sameNumber(DEFAULT_MONTANT_COTISATION)))
            .andExpect(jsonPath("$.frequence").value(DEFAULT_FREQUENCE.toString()))
            .andExpect(jsonPath("$.dateDebut").value(DEFAULT_DATE_DEBUT.toString()))
            .andExpect(jsonPath("$.dateFin").value(DEFAULT_DATE_FIN.toString()))
            .andExpect(jsonPath("$.statut").value(DEFAULT_STATUT.toString()));
    }

    @Test
    @Transactional
    void getTontinesByIdFiltering() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        Long id = tontine.getId();

        defaultTontineFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultTontineFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultTontineFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllTontinesByCodeTontineIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where codeTontine equals to
        defaultTontineFiltering("codeTontine.equals=" + DEFAULT_CODE_TONTINE, "codeTontine.equals=" + UPDATED_CODE_TONTINE);
    }

    @Test
    @Transactional
    void getAllTontinesByCodeTontineIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where codeTontine in
        defaultTontineFiltering(
            "codeTontine.in=" + DEFAULT_CODE_TONTINE + "," + UPDATED_CODE_TONTINE,
            "codeTontine.in=" + UPDATED_CODE_TONTINE
        );
    }

    @Test
    @Transactional
    void getAllTontinesByCodeTontineIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where codeTontine is not null
        defaultTontineFiltering("codeTontine.specified=true", "codeTontine.specified=false");
    }

    @Test
    @Transactional
    void getAllTontinesByCodeTontineContainsSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where codeTontine contains
        defaultTontineFiltering("codeTontine.contains=" + DEFAULT_CODE_TONTINE, "codeTontine.contains=" + UPDATED_CODE_TONTINE);
    }

    @Test
    @Transactional
    void getAllTontinesByCodeTontineNotContainsSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where codeTontine does not contain
        defaultTontineFiltering("codeTontine.doesNotContain=" + UPDATED_CODE_TONTINE, "codeTontine.doesNotContain=" + DEFAULT_CODE_TONTINE);
    }

    @Test
    @Transactional
    void getAllTontinesByNomIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where nom equals to
        defaultTontineFiltering("nom.equals=" + DEFAULT_NOM, "nom.equals=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllTontinesByNomIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where nom in
        defaultTontineFiltering("nom.in=" + DEFAULT_NOM + "," + UPDATED_NOM, "nom.in=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllTontinesByNomIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where nom is not null
        defaultTontineFiltering("nom.specified=true", "nom.specified=false");
    }

    @Test
    @Transactional
    void getAllTontinesByNomContainsSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where nom contains
        defaultTontineFiltering("nom.contains=" + DEFAULT_NOM, "nom.contains=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllTontinesByNomNotContainsSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where nom does not contain
        defaultTontineFiltering("nom.doesNotContain=" + UPDATED_NOM, "nom.doesNotContain=" + DEFAULT_NOM);
    }

    @Test
    @Transactional
    void getAllTontinesByDescriptionIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where description equals to
        defaultTontineFiltering("description.equals=" + DEFAULT_DESCRIPTION, "description.equals=" + UPDATED_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllTontinesByDescriptionIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where description in
        defaultTontineFiltering(
            "description.in=" + DEFAULT_DESCRIPTION + "," + UPDATED_DESCRIPTION,
            "description.in=" + UPDATED_DESCRIPTION
        );
    }

    @Test
    @Transactional
    void getAllTontinesByDescriptionIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where description is not null
        defaultTontineFiltering("description.specified=true", "description.specified=false");
    }

    @Test
    @Transactional
    void getAllTontinesByDescriptionContainsSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where description contains
        defaultTontineFiltering("description.contains=" + DEFAULT_DESCRIPTION, "description.contains=" + UPDATED_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllTontinesByDescriptionNotContainsSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where description does not contain
        defaultTontineFiltering("description.doesNotContain=" + UPDATED_DESCRIPTION, "description.doesNotContain=" + DEFAULT_DESCRIPTION);
    }

    @Test
    @Transactional
    void getAllTontinesByMontantCotisationIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where montantCotisation equals to
        defaultTontineFiltering(
            "montantCotisation.equals=" + DEFAULT_MONTANT_COTISATION,
            "montantCotisation.equals=" + UPDATED_MONTANT_COTISATION
        );
    }

    @Test
    @Transactional
    void getAllTontinesByMontantCotisationIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where montantCotisation in
        defaultTontineFiltering(
            "montantCotisation.in=" + DEFAULT_MONTANT_COTISATION + "," + UPDATED_MONTANT_COTISATION,
            "montantCotisation.in=" + UPDATED_MONTANT_COTISATION
        );
    }

    @Test
    @Transactional
    void getAllTontinesByMontantCotisationIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where montantCotisation is not null
        defaultTontineFiltering("montantCotisation.specified=true", "montantCotisation.specified=false");
    }

    @Test
    @Transactional
    void getAllTontinesByMontantCotisationIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where montantCotisation is greater than or equal to
        defaultTontineFiltering(
            "montantCotisation.greaterThanOrEqual=" + DEFAULT_MONTANT_COTISATION,
            "montantCotisation.greaterThanOrEqual=" + UPDATED_MONTANT_COTISATION
        );
    }

    @Test
    @Transactional
    void getAllTontinesByMontantCotisationIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where montantCotisation is less than or equal to
        defaultTontineFiltering(
            "montantCotisation.lessThanOrEqual=" + DEFAULT_MONTANT_COTISATION,
            "montantCotisation.lessThanOrEqual=" + SMALLER_MONTANT_COTISATION
        );
    }

    @Test
    @Transactional
    void getAllTontinesByMontantCotisationIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where montantCotisation is less than
        defaultTontineFiltering(
            "montantCotisation.lessThan=" + UPDATED_MONTANT_COTISATION,
            "montantCotisation.lessThan=" + DEFAULT_MONTANT_COTISATION
        );
    }

    @Test
    @Transactional
    void getAllTontinesByMontantCotisationIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where montantCotisation is greater than
        defaultTontineFiltering(
            "montantCotisation.greaterThan=" + SMALLER_MONTANT_COTISATION,
            "montantCotisation.greaterThan=" + DEFAULT_MONTANT_COTISATION
        );
    }

    @Test
    @Transactional
    void getAllTontinesByFrequenceIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where frequence equals to
        defaultTontineFiltering("frequence.equals=" + DEFAULT_FREQUENCE, "frequence.equals=" + UPDATED_FREQUENCE);
    }

    @Test
    @Transactional
    void getAllTontinesByFrequenceIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where frequence in
        defaultTontineFiltering("frequence.in=" + DEFAULT_FREQUENCE + "," + UPDATED_FREQUENCE, "frequence.in=" + UPDATED_FREQUENCE);
    }

    @Test
    @Transactional
    void getAllTontinesByFrequenceIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where frequence is not null
        defaultTontineFiltering("frequence.specified=true", "frequence.specified=false");
    }

    @Test
    @Transactional
    void getAllTontinesByDateDebutIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where dateDebut equals to
        defaultTontineFiltering("dateDebut.equals=" + DEFAULT_DATE_DEBUT, "dateDebut.equals=" + UPDATED_DATE_DEBUT);
    }

    @Test
    @Transactional
    void getAllTontinesByDateDebutIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where dateDebut in
        defaultTontineFiltering("dateDebut.in=" + DEFAULT_DATE_DEBUT + "," + UPDATED_DATE_DEBUT, "dateDebut.in=" + UPDATED_DATE_DEBUT);
    }

    @Test
    @Transactional
    void getAllTontinesByDateDebutIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where dateDebut is not null
        defaultTontineFiltering("dateDebut.specified=true", "dateDebut.specified=false");
    }

    @Test
    @Transactional
    void getAllTontinesByDateDebutIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where dateDebut is greater than or equal to
        defaultTontineFiltering("dateDebut.greaterThanOrEqual=" + DEFAULT_DATE_DEBUT, "dateDebut.greaterThanOrEqual=" + UPDATED_DATE_DEBUT);
    }

    @Test
    @Transactional
    void getAllTontinesByDateDebutIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where dateDebut is less than or equal to
        defaultTontineFiltering("dateDebut.lessThanOrEqual=" + DEFAULT_DATE_DEBUT, "dateDebut.lessThanOrEqual=" + SMALLER_DATE_DEBUT);
    }

    @Test
    @Transactional
    void getAllTontinesByDateDebutIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where dateDebut is less than
        defaultTontineFiltering("dateDebut.lessThan=" + UPDATED_DATE_DEBUT, "dateDebut.lessThan=" + DEFAULT_DATE_DEBUT);
    }

    @Test
    @Transactional
    void getAllTontinesByDateDebutIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where dateDebut is greater than
        defaultTontineFiltering("dateDebut.greaterThan=" + SMALLER_DATE_DEBUT, "dateDebut.greaterThan=" + DEFAULT_DATE_DEBUT);
    }

    @Test
    @Transactional
    void getAllTontinesByDateFinIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where dateFin equals to
        defaultTontineFiltering("dateFin.equals=" + DEFAULT_DATE_FIN, "dateFin.equals=" + UPDATED_DATE_FIN);
    }

    @Test
    @Transactional
    void getAllTontinesByDateFinIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where dateFin in
        defaultTontineFiltering("dateFin.in=" + DEFAULT_DATE_FIN + "," + UPDATED_DATE_FIN, "dateFin.in=" + UPDATED_DATE_FIN);
    }

    @Test
    @Transactional
    void getAllTontinesByDateFinIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where dateFin is not null
        defaultTontineFiltering("dateFin.specified=true", "dateFin.specified=false");
    }

    @Test
    @Transactional
    void getAllTontinesByDateFinIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where dateFin is greater than or equal to
        defaultTontineFiltering("dateFin.greaterThanOrEqual=" + DEFAULT_DATE_FIN, "dateFin.greaterThanOrEqual=" + UPDATED_DATE_FIN);
    }

    @Test
    @Transactional
    void getAllTontinesByDateFinIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where dateFin is less than or equal to
        defaultTontineFiltering("dateFin.lessThanOrEqual=" + DEFAULT_DATE_FIN, "dateFin.lessThanOrEqual=" + SMALLER_DATE_FIN);
    }

    @Test
    @Transactional
    void getAllTontinesByDateFinIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where dateFin is less than
        defaultTontineFiltering("dateFin.lessThan=" + UPDATED_DATE_FIN, "dateFin.lessThan=" + DEFAULT_DATE_FIN);
    }

    @Test
    @Transactional
    void getAllTontinesByDateFinIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where dateFin is greater than
        defaultTontineFiltering("dateFin.greaterThan=" + SMALLER_DATE_FIN, "dateFin.greaterThan=" + DEFAULT_DATE_FIN);
    }

    @Test
    @Transactional
    void getAllTontinesByStatutIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where statut equals to
        defaultTontineFiltering("statut.equals=" + DEFAULT_STATUT, "statut.equals=" + UPDATED_STATUT);
    }

    @Test
    @Transactional
    void getAllTontinesByStatutIsInShouldWork() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where statut in
        defaultTontineFiltering("statut.in=" + DEFAULT_STATUT + "," + UPDATED_STATUT, "statut.in=" + UPDATED_STATUT);
    }

    @Test
    @Transactional
    void getAllTontinesByStatutIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        // Get all the tontineList where statut is not null
        defaultTontineFiltering("statut.specified=true", "statut.specified=false");
    }

    @Test
    @Transactional
    void getAllTontinesByAgenceIsEqualToSomething() throws Exception {
        Agence agence;
        if (TestUtil.findAll(em, Agence.class).isEmpty()) {
            tontineRepository.saveAndFlush(tontine);
            agence = AgenceResourceIT.createEntity();
        } else {
            agence = TestUtil.findAll(em, Agence.class).get(0);
        }
        em.persist(agence);
        em.flush();
        tontine.setAgence(agence);
        tontineRepository.saveAndFlush(tontine);
        Long agenceId = agence.getId();
        // Get all the tontineList where agence equals to agenceId
        defaultTontineShouldBeFound("agenceId.equals=" + agenceId);

        // Get all the tontineList where agence equals to (agenceId + 1)
        defaultTontineShouldNotBeFound("agenceId.equals=" + (agenceId + 1));
    }

    @Test
    @Transactional
    void getAllTontinesByClientsIsEqualToSomething() throws Exception {
        Client clients;
        if (TestUtil.findAll(em, Client.class).isEmpty()) {
            tontineRepository.saveAndFlush(tontine);
            clients = ClientResourceIT.createEntity(em);
        } else {
            clients = TestUtil.findAll(em, Client.class).get(0);
        }
        em.persist(clients);
        em.flush();
        tontine.addClients(clients);
        tontineRepository.saveAndFlush(tontine);
        Long clientsId = clients.getId();
        // Get all the tontineList where clients equals to clientsId
        defaultTontineShouldBeFound("clientsId.equals=" + clientsId);

        // Get all the tontineList where clients equals to (clientsId + 1)
        defaultTontineShouldNotBeFound("clientsId.equals=" + (clientsId + 1));
    }

    private void defaultTontineFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultTontineShouldBeFound(shouldBeFound);
        defaultTontineShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultTontineShouldBeFound(String filter) throws Exception {
        restTontineMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(tontine.getId().intValue())))
            .andExpect(jsonPath("$.[*].codeTontine").value(hasItem(DEFAULT_CODE_TONTINE)))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].montantCotisation").value(hasItem(sameNumber(DEFAULT_MONTANT_COTISATION))))
            .andExpect(jsonPath("$.[*].frequence").value(hasItem(DEFAULT_FREQUENCE.toString())))
            .andExpect(jsonPath("$.[*].dateDebut").value(hasItem(DEFAULT_DATE_DEBUT.toString())))
            .andExpect(jsonPath("$.[*].dateFin").value(hasItem(DEFAULT_DATE_FIN.toString())))
            .andExpect(jsonPath("$.[*].statut").value(hasItem(DEFAULT_STATUT.toString())));

        // Check, that the count call also returns 1
        restTontineMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultTontineShouldNotBeFound(String filter) throws Exception {
        restTontineMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restTontineMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingTontine() throws Exception {
        // Get the tontine
        restTontineMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingTontine() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        tontineSearchRepository.save(tontine);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(tontineSearchRepository.findAll());

        // Update the tontine
        Tontine updatedTontine = tontineRepository.findById(tontine.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedTontine are not directly saved in db
        em.detach(updatedTontine);
        updatedTontine
            .codeTontine(UPDATED_CODE_TONTINE)
            .nom(UPDATED_NOM)
            .description(UPDATED_DESCRIPTION)
            .montantCotisation(UPDATED_MONTANT_COTISATION)
            .frequence(UPDATED_FREQUENCE)
            .dateDebut(UPDATED_DATE_DEBUT)
            .dateFin(UPDATED_DATE_FIN)
            .statut(UPDATED_STATUT);
        TontineDTO tontineDTO = tontineMapper.toDto(updatedTontine);

        restTontineMockMvc
            .perform(
                put(ENTITY_API_URL_ID, tontineDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO))
            )
            .andExpect(status().isOk());

        // Validate the Tontine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedTontineToMatchAllProperties(updatedTontine);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(tontineSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Tontine> tontineSearchList = Streamable.of(tontineSearchRepository.findAll()).toList();
                Tontine testTontineSearch = tontineSearchList.get(searchDatabaseSizeAfter - 1);

                assertTontineAllPropertiesEquals(testTontineSearch, updatedTontine);
            });
    }

    @Test
    @Transactional
    void putNonExistingTontine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        tontine.setId(longCount.incrementAndGet());

        // Create the Tontine
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTontineMockMvc
            .perform(
                put(ENTITY_API_URL_ID, tontineDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tontine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchTontine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        tontine.setId(longCount.incrementAndGet());

        // Create the Tontine
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTontineMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(tontineDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tontine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamTontine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        tontine.setId(longCount.incrementAndGet());

        // Create the Tontine
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTontineMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tontineDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Tontine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateTontineWithPatch() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tontine using partial update
        Tontine partialUpdatedTontine = new Tontine();
        partialUpdatedTontine.setId(tontine.getId());

        partialUpdatedTontine.codeTontine(UPDATED_CODE_TONTINE).nom(UPDATED_NOM);

        restTontineMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTontine.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTontine))
            )
            .andExpect(status().isOk());

        // Validate the Tontine in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTontineUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedTontine, tontine), getPersistedTontine(tontine));
    }

    @Test
    @Transactional
    void fullUpdateTontineWithPatch() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tontine using partial update
        Tontine partialUpdatedTontine = new Tontine();
        partialUpdatedTontine.setId(tontine.getId());

        partialUpdatedTontine
            .codeTontine(UPDATED_CODE_TONTINE)
            .nom(UPDATED_NOM)
            .description(UPDATED_DESCRIPTION)
            .montantCotisation(UPDATED_MONTANT_COTISATION)
            .frequence(UPDATED_FREQUENCE)
            .dateDebut(UPDATED_DATE_DEBUT)
            .dateFin(UPDATED_DATE_FIN)
            .statut(UPDATED_STATUT);

        restTontineMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTontine.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTontine))
            )
            .andExpect(status().isOk());

        // Validate the Tontine in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTontineUpdatableFieldsEquals(partialUpdatedTontine, getPersistedTontine(partialUpdatedTontine));
    }

    @Test
    @Transactional
    void patchNonExistingTontine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        tontine.setId(longCount.incrementAndGet());

        // Create the Tontine
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTontineMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, tontineDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(tontineDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tontine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchTontine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        tontine.setId(longCount.incrementAndGet());

        // Create the Tontine
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTontineMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(tontineDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tontine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamTontine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        tontine.setId(longCount.incrementAndGet());

        // Create the Tontine
        TontineDTO tontineDTO = tontineMapper.toDto(tontine);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTontineMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(tontineDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Tontine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteTontine() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);
        tontineRepository.save(tontine);
        tontineSearchRepository.save(tontine);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the tontine
        restTontineMockMvc
            .perform(delete(ENTITY_API_URL_ID, tontine.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(tontineSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchTontine() throws Exception {
        // Initialize the database
        insertedTontine = tontineRepository.saveAndFlush(tontine);
        tontineSearchRepository.save(tontine);

        // Search the tontine
        restTontineMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + tontine.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(tontine.getId().intValue())))
            .andExpect(jsonPath("$.[*].codeTontine").value(hasItem(DEFAULT_CODE_TONTINE)))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].montantCotisation").value(hasItem(sameNumber(DEFAULT_MONTANT_COTISATION))))
            .andExpect(jsonPath("$.[*].frequence").value(hasItem(DEFAULT_FREQUENCE.toString())))
            .andExpect(jsonPath("$.[*].dateDebut").value(hasItem(DEFAULT_DATE_DEBUT.toString())))
            .andExpect(jsonPath("$.[*].dateFin").value(hasItem(DEFAULT_DATE_FIN.toString())))
            .andExpect(jsonPath("$.[*].statut").value(hasItem(DEFAULT_STATUT.toString())));
    }

    protected long getRepositoryCount() {
        return tontineRepository.count();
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

    protected Tontine getPersistedTontine(Tontine tontine) {
        return tontineRepository.findById(tontine.getId()).orElseThrow();
    }

    protected void assertPersistedTontineToMatchAllProperties(Tontine expectedTontine) {
        assertTontineAllPropertiesEquals(expectedTontine, getPersistedTontine(expectedTontine));
    }

    protected void assertPersistedTontineToMatchUpdatableProperties(Tontine expectedTontine) {
        assertTontineAllUpdatablePropertiesEquals(expectedTontine, getPersistedTontine(expectedTontine));
    }
}
