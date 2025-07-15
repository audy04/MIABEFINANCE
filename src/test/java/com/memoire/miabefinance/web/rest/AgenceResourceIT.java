package com.memoire.miabefinance.web.rest;

import static com.memoire.miabefinance.domain.AgenceAsserts.*;
import static com.memoire.miabefinance.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.memoire.miabefinance.IntegrationTest;
import com.memoire.miabefinance.domain.Agence;
import com.memoire.miabefinance.domain.Gerant;
import com.memoire.miabefinance.repository.AgenceRepository;
import com.memoire.miabefinance.repository.search.AgenceSearchRepository;
import com.memoire.miabefinance.service.AgenceService;
import com.memoire.miabefinance.service.dto.AgenceDTO;
import com.memoire.miabefinance.service.mapper.AgenceMapper;
import jakarta.persistence.EntityManager;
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
 * Integration tests for the {@link AgenceResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class AgenceResourceIT {

    private static final String DEFAULT_NOM = "AAAAAAAAAA";
    private static final String UPDATED_NOM = "BBBBBBBBBB";

    private static final String DEFAULT_LOCALISATION = "AAAAAAAAAA";
    private static final String UPDATED_LOCALISATION = "BBBBBBBBBB";

    private static final String DEFAULT_CODE_AGENCE = "AAAAAAAAAA";
    private static final String UPDATED_CODE_AGENCE = "BBBBBBBBBB";

    private static final String DEFAULT_CONTACT = "AAAAAAAAAA";
    private static final String UPDATED_CONTACT = "BBBBBBBBBB";

    private static final String DEFAULT_VILLE = "AAAAAAAAAA";
    private static final String UPDATED_VILLE = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/agences";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/agences/_search";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private AgenceRepository agenceRepository;

    @Mock
    private AgenceRepository agenceRepositoryMock;

    @Autowired
    private AgenceMapper agenceMapper;

    @Mock
    private AgenceService agenceServiceMock;

    @Autowired
    private AgenceSearchRepository agenceSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restAgenceMockMvc;

    private Agence agence;

    private Agence insertedAgence;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Agence createEntity() {
        return new Agence()
            .nom(DEFAULT_NOM)
            .localisation(DEFAULT_LOCALISATION)
            .codeAgence(DEFAULT_CODE_AGENCE)
            .contact(DEFAULT_CONTACT)
            .ville(DEFAULT_VILLE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Agence createUpdatedEntity() {
        return new Agence()
            .nom(UPDATED_NOM)
            .localisation(UPDATED_LOCALISATION)
            .codeAgence(UPDATED_CODE_AGENCE)
            .contact(UPDATED_CONTACT)
            .ville(UPDATED_VILLE);
    }

    @BeforeEach
    void initTest() {
        agence = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedAgence != null) {
            agenceRepository.delete(insertedAgence);
            agenceSearchRepository.delete(insertedAgence);
            insertedAgence = null;
        }
    }

    @Test
    @Transactional
    void createAgence() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        // Create the Agence
        AgenceDTO agenceDTO = agenceMapper.toDto(agence);
        var returnedAgenceDTO = om.readValue(
            restAgenceMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(agenceDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            AgenceDTO.class
        );

        // Validate the Agence in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedAgence = agenceMapper.toEntity(returnedAgenceDTO);
        assertAgenceUpdatableFieldsEquals(returnedAgence, getPersistedAgence(returnedAgence));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(agenceSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedAgence = returnedAgence;
    }

    @Test
    @Transactional
    void createAgenceWithExistingId() throws Exception {
        // Create the Agence with an existing ID
        agence.setId(1L);
        AgenceDTO agenceDTO = agenceMapper.toDto(agence);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(agenceSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restAgenceMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(agenceDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Agence in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        // set the field null
        agence.setNom(null);

        // Create the Agence, which fails.
        AgenceDTO agenceDTO = agenceMapper.toDto(agence);

        restAgenceMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(agenceDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkLocalisationIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        // set the field null
        agence.setLocalisation(null);

        // Create the Agence, which fails.
        AgenceDTO agenceDTO = agenceMapper.toDto(agence);

        restAgenceMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(agenceDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkCodeAgenceIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        // set the field null
        agence.setCodeAgence(null);

        // Create the Agence, which fails.
        AgenceDTO agenceDTO = agenceMapper.toDto(agence);

        restAgenceMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(agenceDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkContactIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        // set the field null
        agence.setContact(null);

        // Create the Agence, which fails.
        AgenceDTO agenceDTO = agenceMapper.toDto(agence);

        restAgenceMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(agenceDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkVilleIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        // set the field null
        agence.setVille(null);

        // Create the Agence, which fails.
        AgenceDTO agenceDTO = agenceMapper.toDto(agence);

        restAgenceMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(agenceDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllAgences() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList
        restAgenceMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(agence.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].localisation").value(hasItem(DEFAULT_LOCALISATION)))
            .andExpect(jsonPath("$.[*].codeAgence").value(hasItem(DEFAULT_CODE_AGENCE)))
            .andExpect(jsonPath("$.[*].contact").value(hasItem(DEFAULT_CONTACT)))
            .andExpect(jsonPath("$.[*].ville").value(hasItem(DEFAULT_VILLE)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllAgencesWithEagerRelationshipsIsEnabled() throws Exception {
        when(agenceServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restAgenceMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(agenceServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllAgencesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(agenceServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restAgenceMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(agenceRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getAgence() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get the agence
        restAgenceMockMvc
            .perform(get(ENTITY_API_URL_ID, agence.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(agence.getId().intValue()))
            .andExpect(jsonPath("$.nom").value(DEFAULT_NOM))
            .andExpect(jsonPath("$.localisation").value(DEFAULT_LOCALISATION))
            .andExpect(jsonPath("$.codeAgence").value(DEFAULT_CODE_AGENCE))
            .andExpect(jsonPath("$.contact").value(DEFAULT_CONTACT))
            .andExpect(jsonPath("$.ville").value(DEFAULT_VILLE));
    }

    @Test
    @Transactional
    void getAgencesByIdFiltering() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        Long id = agence.getId();

        defaultAgenceFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultAgenceFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultAgenceFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllAgencesByNomIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where nom equals to
        defaultAgenceFiltering("nom.equals=" + DEFAULT_NOM, "nom.equals=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllAgencesByNomIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where nom in
        defaultAgenceFiltering("nom.in=" + DEFAULT_NOM + "," + UPDATED_NOM, "nom.in=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllAgencesByNomIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where nom is not null
        defaultAgenceFiltering("nom.specified=true", "nom.specified=false");
    }

    @Test
    @Transactional
    void getAllAgencesByNomContainsSomething() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where nom contains
        defaultAgenceFiltering("nom.contains=" + DEFAULT_NOM, "nom.contains=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllAgencesByNomNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where nom does not contain
        defaultAgenceFiltering("nom.doesNotContain=" + UPDATED_NOM, "nom.doesNotContain=" + DEFAULT_NOM);
    }

    @Test
    @Transactional
    void getAllAgencesByLocalisationIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where localisation equals to
        defaultAgenceFiltering("localisation.equals=" + DEFAULT_LOCALISATION, "localisation.equals=" + UPDATED_LOCALISATION);
    }

    @Test
    @Transactional
    void getAllAgencesByLocalisationIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where localisation in
        defaultAgenceFiltering(
            "localisation.in=" + DEFAULT_LOCALISATION + "," + UPDATED_LOCALISATION,
            "localisation.in=" + UPDATED_LOCALISATION
        );
    }

    @Test
    @Transactional
    void getAllAgencesByLocalisationIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where localisation is not null
        defaultAgenceFiltering("localisation.specified=true", "localisation.specified=false");
    }

    @Test
    @Transactional
    void getAllAgencesByLocalisationContainsSomething() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where localisation contains
        defaultAgenceFiltering("localisation.contains=" + DEFAULT_LOCALISATION, "localisation.contains=" + UPDATED_LOCALISATION);
    }

    @Test
    @Transactional
    void getAllAgencesByLocalisationNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where localisation does not contain
        defaultAgenceFiltering(
            "localisation.doesNotContain=" + UPDATED_LOCALISATION,
            "localisation.doesNotContain=" + DEFAULT_LOCALISATION
        );
    }

    @Test
    @Transactional
    void getAllAgencesByCodeAgenceIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where codeAgence equals to
        defaultAgenceFiltering("codeAgence.equals=" + DEFAULT_CODE_AGENCE, "codeAgence.equals=" + UPDATED_CODE_AGENCE);
    }

    @Test
    @Transactional
    void getAllAgencesByCodeAgenceIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where codeAgence in
        defaultAgenceFiltering("codeAgence.in=" + DEFAULT_CODE_AGENCE + "," + UPDATED_CODE_AGENCE, "codeAgence.in=" + UPDATED_CODE_AGENCE);
    }

    @Test
    @Transactional
    void getAllAgencesByCodeAgenceIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where codeAgence is not null
        defaultAgenceFiltering("codeAgence.specified=true", "codeAgence.specified=false");
    }

    @Test
    @Transactional
    void getAllAgencesByCodeAgenceContainsSomething() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where codeAgence contains
        defaultAgenceFiltering("codeAgence.contains=" + DEFAULT_CODE_AGENCE, "codeAgence.contains=" + UPDATED_CODE_AGENCE);
    }

    @Test
    @Transactional
    void getAllAgencesByCodeAgenceNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where codeAgence does not contain
        defaultAgenceFiltering("codeAgence.doesNotContain=" + UPDATED_CODE_AGENCE, "codeAgence.doesNotContain=" + DEFAULT_CODE_AGENCE);
    }

    @Test
    @Transactional
    void getAllAgencesByContactIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where contact equals to
        defaultAgenceFiltering("contact.equals=" + DEFAULT_CONTACT, "contact.equals=" + UPDATED_CONTACT);
    }

    @Test
    @Transactional
    void getAllAgencesByContactIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where contact in
        defaultAgenceFiltering("contact.in=" + DEFAULT_CONTACT + "," + UPDATED_CONTACT, "contact.in=" + UPDATED_CONTACT);
    }

    @Test
    @Transactional
    void getAllAgencesByContactIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where contact is not null
        defaultAgenceFiltering("contact.specified=true", "contact.specified=false");
    }

    @Test
    @Transactional
    void getAllAgencesByContactContainsSomething() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where contact contains
        defaultAgenceFiltering("contact.contains=" + DEFAULT_CONTACT, "contact.contains=" + UPDATED_CONTACT);
    }

    @Test
    @Transactional
    void getAllAgencesByContactNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where contact does not contain
        defaultAgenceFiltering("contact.doesNotContain=" + UPDATED_CONTACT, "contact.doesNotContain=" + DEFAULT_CONTACT);
    }

    @Test
    @Transactional
    void getAllAgencesByVilleIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where ville equals to
        defaultAgenceFiltering("ville.equals=" + DEFAULT_VILLE, "ville.equals=" + UPDATED_VILLE);
    }

    @Test
    @Transactional
    void getAllAgencesByVilleIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where ville in
        defaultAgenceFiltering("ville.in=" + DEFAULT_VILLE + "," + UPDATED_VILLE, "ville.in=" + UPDATED_VILLE);
    }

    @Test
    @Transactional
    void getAllAgencesByVilleIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where ville is not null
        defaultAgenceFiltering("ville.specified=true", "ville.specified=false");
    }

    @Test
    @Transactional
    void getAllAgencesByVilleContainsSomething() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where ville contains
        defaultAgenceFiltering("ville.contains=" + DEFAULT_VILLE, "ville.contains=" + UPDATED_VILLE);
    }

    @Test
    @Transactional
    void getAllAgencesByVilleNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        // Get all the agenceList where ville does not contain
        defaultAgenceFiltering("ville.doesNotContain=" + UPDATED_VILLE, "ville.doesNotContain=" + DEFAULT_VILLE);
    }

    @Test
    @Transactional
    void getAllAgencesByGerantIsEqualToSomething() throws Exception {
        Gerant gerant;
        if (TestUtil.findAll(em, Gerant.class).isEmpty()) {
            agenceRepository.saveAndFlush(agence);
            gerant = GerantResourceIT.createEntity(em);
        } else {
            gerant = TestUtil.findAll(em, Gerant.class).get(0);
        }
        em.persist(gerant);
        em.flush();
        agence.setGerant(gerant);
        agenceRepository.saveAndFlush(agence);
        Long gerantId = gerant.getId();
        // Get all the agenceList where gerant equals to gerantId
        defaultAgenceShouldBeFound("gerantId.equals=" + gerantId);

        // Get all the agenceList where gerant equals to (gerantId + 1)
        defaultAgenceShouldNotBeFound("gerantId.equals=" + (gerantId + 1));
    }

    private void defaultAgenceFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultAgenceShouldBeFound(shouldBeFound);
        defaultAgenceShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultAgenceShouldBeFound(String filter) throws Exception {
        restAgenceMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(agence.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].localisation").value(hasItem(DEFAULT_LOCALISATION)))
            .andExpect(jsonPath("$.[*].codeAgence").value(hasItem(DEFAULT_CODE_AGENCE)))
            .andExpect(jsonPath("$.[*].contact").value(hasItem(DEFAULT_CONTACT)))
            .andExpect(jsonPath("$.[*].ville").value(hasItem(DEFAULT_VILLE)));

        // Check, that the count call also returns 1
        restAgenceMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultAgenceShouldNotBeFound(String filter) throws Exception {
        restAgenceMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restAgenceMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingAgence() throws Exception {
        // Get the agence
        restAgenceMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingAgence() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        agenceSearchRepository.save(agence);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(agenceSearchRepository.findAll());

        // Update the agence
        Agence updatedAgence = agenceRepository.findById(agence.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedAgence are not directly saved in db
        em.detach(updatedAgence);
        updatedAgence
            .nom(UPDATED_NOM)
            .localisation(UPDATED_LOCALISATION)
            .codeAgence(UPDATED_CODE_AGENCE)
            .contact(UPDATED_CONTACT)
            .ville(UPDATED_VILLE);
        AgenceDTO agenceDTO = agenceMapper.toDto(updatedAgence);

        restAgenceMockMvc
            .perform(
                put(ENTITY_API_URL_ID, agenceDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(agenceDTO))
            )
            .andExpect(status().isOk());

        // Validate the Agence in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedAgenceToMatchAllProperties(updatedAgence);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(agenceSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Agence> agenceSearchList = Streamable.of(agenceSearchRepository.findAll()).toList();
                Agence testAgenceSearch = agenceSearchList.get(searchDatabaseSizeAfter - 1);

                assertAgenceAllPropertiesEquals(testAgenceSearch, updatedAgence);
            });
    }

    @Test
    @Transactional
    void putNonExistingAgence() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        agence.setId(longCount.incrementAndGet());

        // Create the Agence
        AgenceDTO agenceDTO = agenceMapper.toDto(agence);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAgenceMockMvc
            .perform(
                put(ENTITY_API_URL_ID, agenceDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(agenceDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Agence in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchAgence() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        agence.setId(longCount.incrementAndGet());

        // Create the Agence
        AgenceDTO agenceDTO = agenceMapper.toDto(agence);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAgenceMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(agenceDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Agence in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamAgence() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        agence.setId(longCount.incrementAndGet());

        // Create the Agence
        AgenceDTO agenceDTO = agenceMapper.toDto(agence);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAgenceMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(agenceDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Agence in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateAgenceWithPatch() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the agence using partial update
        Agence partialUpdatedAgence = new Agence();
        partialUpdatedAgence.setId(agence.getId());

        partialUpdatedAgence.codeAgence(UPDATED_CODE_AGENCE).contact(UPDATED_CONTACT);

        restAgenceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAgence.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAgence))
            )
            .andExpect(status().isOk());

        // Validate the Agence in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAgenceUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedAgence, agence), getPersistedAgence(agence));
    }

    @Test
    @Transactional
    void fullUpdateAgenceWithPatch() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the agence using partial update
        Agence partialUpdatedAgence = new Agence();
        partialUpdatedAgence.setId(agence.getId());

        partialUpdatedAgence
            .nom(UPDATED_NOM)
            .localisation(UPDATED_LOCALISATION)
            .codeAgence(UPDATED_CODE_AGENCE)
            .contact(UPDATED_CONTACT)
            .ville(UPDATED_VILLE);

        restAgenceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAgence.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAgence))
            )
            .andExpect(status().isOk());

        // Validate the Agence in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAgenceUpdatableFieldsEquals(partialUpdatedAgence, getPersistedAgence(partialUpdatedAgence));
    }

    @Test
    @Transactional
    void patchNonExistingAgence() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        agence.setId(longCount.incrementAndGet());

        // Create the Agence
        AgenceDTO agenceDTO = agenceMapper.toDto(agence);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAgenceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, agenceDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(agenceDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Agence in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchAgence() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        agence.setId(longCount.incrementAndGet());

        // Create the Agence
        AgenceDTO agenceDTO = agenceMapper.toDto(agence);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAgenceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(agenceDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Agence in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamAgence() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        agence.setId(longCount.incrementAndGet());

        // Create the Agence
        AgenceDTO agenceDTO = agenceMapper.toDto(agence);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAgenceMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(agenceDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Agence in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteAgence() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);
        agenceRepository.save(agence);
        agenceSearchRepository.save(agence);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the agence
        restAgenceMockMvc
            .perform(delete(ENTITY_API_URL_ID, agence.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(agenceSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchAgence() throws Exception {
        // Initialize the database
        insertedAgence = agenceRepository.saveAndFlush(agence);
        agenceSearchRepository.save(agence);

        // Search the agence
        restAgenceMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + agence.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(agence.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].localisation").value(hasItem(DEFAULT_LOCALISATION)))
            .andExpect(jsonPath("$.[*].codeAgence").value(hasItem(DEFAULT_CODE_AGENCE)))
            .andExpect(jsonPath("$.[*].contact").value(hasItem(DEFAULT_CONTACT)))
            .andExpect(jsonPath("$.[*].ville").value(hasItem(DEFAULT_VILLE)));
    }

    protected long getRepositoryCount() {
        return agenceRepository.count();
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

    protected Agence getPersistedAgence(Agence agence) {
        return agenceRepository.findById(agence.getId()).orElseThrow();
    }

    protected void assertPersistedAgenceToMatchAllProperties(Agence expectedAgence) {
        assertAgenceAllPropertiesEquals(expectedAgence, getPersistedAgence(expectedAgence));
    }

    protected void assertPersistedAgenceToMatchUpdatableProperties(Agence expectedAgence) {
        assertAgenceAllUpdatablePropertiesEquals(expectedAgence, getPersistedAgence(expectedAgence));
    }
}
