package com.memoire.miabefinance.web.rest;

import static com.memoire.miabefinance.domain.GerantAsserts.*;
import static com.memoire.miabefinance.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.memoire.miabefinance.IntegrationTest;
import com.memoire.miabefinance.domain.Gerant;
import com.memoire.miabefinance.domain.User;
import com.memoire.miabefinance.repository.GerantRepository;
import com.memoire.miabefinance.repository.UserRepository;
import com.memoire.miabefinance.repository.search.GerantSearchRepository;
import com.memoire.miabefinance.service.GerantService;
import com.memoire.miabefinance.service.dto.GerantDTO;
import com.memoire.miabefinance.service.mapper.GerantMapper;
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
 * Integration tests for the {@link GerantResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class GerantResourceIT {

    private static final String DEFAULT_NOM = "AAAAAAAAAA";
    private static final String UPDATED_NOM = "BBBBBBBBBB";

    private static final String DEFAULT_PRENOMS = "AAAAAAAAAA";
    private static final String UPDATED_PRENOMS = "BBBBBBBBBB";

    private static final String DEFAULT_EMAIL = "AAAAAAAAAA";
    private static final String UPDATED_EMAIL = "BBBBBBBBBB";

    private static final String DEFAULT_TELEPHONE = "AAAAAAAAAA";
    private static final String UPDATED_TELEPHONE = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/gerants";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/gerants/_search";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private GerantRepository gerantRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private GerantRepository gerantRepositoryMock;

    @Autowired
    private GerantMapper gerantMapper;

    @Mock
    private GerantService gerantServiceMock;

    @Autowired
    private GerantSearchRepository gerantSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restGerantMockMvc;

    private Gerant gerant;

    private Gerant insertedGerant;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Gerant createEntity(EntityManager em) {
        Gerant gerant = new Gerant().nom(DEFAULT_NOM).prenoms(DEFAULT_PRENOMS).email(DEFAULT_EMAIL).telephone(DEFAULT_TELEPHONE);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        gerant.setUser(user);
        return gerant;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Gerant createUpdatedEntity(EntityManager em) {
        Gerant updatedGerant = new Gerant().nom(UPDATED_NOM).prenoms(UPDATED_PRENOMS).email(UPDATED_EMAIL).telephone(UPDATED_TELEPHONE);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        updatedGerant.setUser(user);
        return updatedGerant;
    }

    @BeforeEach
    void initTest() {
        gerant = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedGerant != null) {
            gerantRepository.delete(insertedGerant);
            gerantSearchRepository.delete(insertedGerant);
            insertedGerant = null;
        }
    }

    @Test
    @Transactional
    void createGerant() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        // Create the Gerant
        GerantDTO gerantDTO = gerantMapper.toDto(gerant);
        var returnedGerantDTO = om.readValue(
            restGerantMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(gerantDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            GerantDTO.class
        );

        // Validate the Gerant in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedGerant = gerantMapper.toEntity(returnedGerantDTO);
        assertGerantUpdatableFieldsEquals(returnedGerant, getPersistedGerant(returnedGerant));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(gerantSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        assertGerantMapsIdRelationshipPersistedValue(gerant, returnedGerant);

        insertedGerant = returnedGerant;
    }

    @Test
    @Transactional
    void createGerantWithExistingId() throws Exception {
        // Create the Gerant with an existing ID
        gerant.setId(1L);
        GerantDTO gerantDTO = gerantMapper.toDto(gerant);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(gerantSearchRepository.findAll());

        // An entity with an existing ID cannot be created, so this API call must fail
        restGerantMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(gerantDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Gerant in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void updateGerantMapsIdAssociationWithNewId() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        // Add a new parent entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();

        // Load the gerant
        Gerant updatedGerant = gerantRepository.findById(gerant.getId()).orElseThrow();
        assertThat(updatedGerant).isNotNull();
        // Disconnect from session so that the updates on updatedGerant are not directly saved in db
        em.detach(updatedGerant);

        // Update the User with new association value
        updatedGerant.setUser(user);
        GerantDTO updatedGerantDTO = gerantMapper.toDto(updatedGerant);
        assertThat(updatedGerantDTO).isNotNull();

        // Update the entity
        restGerantMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedGerantDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedGerantDTO))
            )
            .andExpect(status().isOk());

        // Validate the Gerant in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);

        /**
         * Validate the id for MapsId, the ids must be same
         * Uncomment the following line for assertion. However, please note that there is a known issue and uncommenting will fail the test.
         * Please look at https://github.com/jhipster/generator-jhipster/issues/9100. You can modify this test as necessary.
         * assertThat(testGerant.getId()).isEqualTo(testGerant.getUser().getId());
         */
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkNomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        // set the field null
        gerant.setNom(null);

        // Create the Gerant, which fails.
        GerantDTO gerantDTO = gerantMapper.toDto(gerant);

        restGerantMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(gerantDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkPrenomsIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        // set the field null
        gerant.setPrenoms(null);

        // Create the Gerant, which fails.
        GerantDTO gerantDTO = gerantMapper.toDto(gerant);

        restGerantMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(gerantDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkEmailIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        // set the field null
        gerant.setEmail(null);

        // Create the Gerant, which fails.
        GerantDTO gerantDTO = gerantMapper.toDto(gerant);

        restGerantMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(gerantDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void checkTelephoneIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        // set the field null
        gerant.setTelephone(null);

        // Create the Gerant, which fails.
        GerantDTO gerantDTO = gerantMapper.toDto(gerant);

        restGerantMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(gerantDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);

        int searchDatabaseSizeAfter = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void getAllGerants() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        // Get all the gerantList
        restGerantMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(gerant.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].prenoms").value(hasItem(DEFAULT_PRENOMS)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)))
            .andExpect(jsonPath("$.[*].telephone").value(hasItem(DEFAULT_TELEPHONE)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllGerantsWithEagerRelationshipsIsEnabled() throws Exception {
        when(gerantServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restGerantMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(gerantServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllGerantsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(gerantServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restGerantMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(gerantRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getGerant() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        // Get the gerant
        restGerantMockMvc
            .perform(get(ENTITY_API_URL_ID, gerant.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(gerant.getId().intValue()))
            .andExpect(jsonPath("$.nom").value(DEFAULT_NOM))
            .andExpect(jsonPath("$.prenoms").value(DEFAULT_PRENOMS))
            .andExpect(jsonPath("$.email").value(DEFAULT_EMAIL))
            .andExpect(jsonPath("$.telephone").value(DEFAULT_TELEPHONE));
    }

    @Test
    @Transactional
    void getGerantsByIdFiltering() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        Long id = gerant.getId();

        defaultGerantFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultGerantFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultGerantFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllGerantsByNomIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        // Get all the gerantList where nom equals to
        defaultGerantFiltering("nom.equals=" + DEFAULT_NOM, "nom.equals=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllGerantsByNomIsInShouldWork() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        // Get all the gerantList where nom in
        defaultGerantFiltering("nom.in=" + DEFAULT_NOM + "," + UPDATED_NOM, "nom.in=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllGerantsByNomIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        // Get all the gerantList where nom is not null
        defaultGerantFiltering("nom.specified=true", "nom.specified=false");
    }

    @Test
    @Transactional
    void getAllGerantsByNomContainsSomething() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        // Get all the gerantList where nom contains
        defaultGerantFiltering("nom.contains=" + DEFAULT_NOM, "nom.contains=" + UPDATED_NOM);
    }

    @Test
    @Transactional
    void getAllGerantsByNomNotContainsSomething() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        // Get all the gerantList where nom does not contain
        defaultGerantFiltering("nom.doesNotContain=" + UPDATED_NOM, "nom.doesNotContain=" + DEFAULT_NOM);
    }

    @Test
    @Transactional
    void getAllGerantsByPrenomsIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        // Get all the gerantList where prenoms equals to
        defaultGerantFiltering("prenoms.equals=" + DEFAULT_PRENOMS, "prenoms.equals=" + UPDATED_PRENOMS);
    }

    @Test
    @Transactional
    void getAllGerantsByPrenomsIsInShouldWork() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        // Get all the gerantList where prenoms in
        defaultGerantFiltering("prenoms.in=" + DEFAULT_PRENOMS + "," + UPDATED_PRENOMS, "prenoms.in=" + UPDATED_PRENOMS);
    }

    @Test
    @Transactional
    void getAllGerantsByPrenomsIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        // Get all the gerantList where prenoms is not null
        defaultGerantFiltering("prenoms.specified=true", "prenoms.specified=false");
    }

    @Test
    @Transactional
    void getAllGerantsByPrenomsContainsSomething() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        // Get all the gerantList where prenoms contains
        defaultGerantFiltering("prenoms.contains=" + DEFAULT_PRENOMS, "prenoms.contains=" + UPDATED_PRENOMS);
    }

    @Test
    @Transactional
    void getAllGerantsByPrenomsNotContainsSomething() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        // Get all the gerantList where prenoms does not contain
        defaultGerantFiltering("prenoms.doesNotContain=" + UPDATED_PRENOMS, "prenoms.doesNotContain=" + DEFAULT_PRENOMS);
    }

    @Test
    @Transactional
    void getAllGerantsByEmailIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        // Get all the gerantList where email equals to
        defaultGerantFiltering("email.equals=" + DEFAULT_EMAIL, "email.equals=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllGerantsByEmailIsInShouldWork() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        // Get all the gerantList where email in
        defaultGerantFiltering("email.in=" + DEFAULT_EMAIL + "," + UPDATED_EMAIL, "email.in=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllGerantsByEmailIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        // Get all the gerantList where email is not null
        defaultGerantFiltering("email.specified=true", "email.specified=false");
    }

    @Test
    @Transactional
    void getAllGerantsByEmailContainsSomething() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        // Get all the gerantList where email contains
        defaultGerantFiltering("email.contains=" + DEFAULT_EMAIL, "email.contains=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllGerantsByEmailNotContainsSomething() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        // Get all the gerantList where email does not contain
        defaultGerantFiltering("email.doesNotContain=" + UPDATED_EMAIL, "email.doesNotContain=" + DEFAULT_EMAIL);
    }

    @Test
    @Transactional
    void getAllGerantsByTelephoneIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        // Get all the gerantList where telephone equals to
        defaultGerantFiltering("telephone.equals=" + DEFAULT_TELEPHONE, "telephone.equals=" + UPDATED_TELEPHONE);
    }

    @Test
    @Transactional
    void getAllGerantsByTelephoneIsInShouldWork() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        // Get all the gerantList where telephone in
        defaultGerantFiltering("telephone.in=" + DEFAULT_TELEPHONE + "," + UPDATED_TELEPHONE, "telephone.in=" + UPDATED_TELEPHONE);
    }

    @Test
    @Transactional
    void getAllGerantsByTelephoneIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        // Get all the gerantList where telephone is not null
        defaultGerantFiltering("telephone.specified=true", "telephone.specified=false");
    }

    @Test
    @Transactional
    void getAllGerantsByTelephoneContainsSomething() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        // Get all the gerantList where telephone contains
        defaultGerantFiltering("telephone.contains=" + DEFAULT_TELEPHONE, "telephone.contains=" + UPDATED_TELEPHONE);
    }

    @Test
    @Transactional
    void getAllGerantsByTelephoneNotContainsSomething() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        // Get all the gerantList where telephone does not contain
        defaultGerantFiltering("telephone.doesNotContain=" + UPDATED_TELEPHONE, "telephone.doesNotContain=" + DEFAULT_TELEPHONE);
    }

    @Test
    @Transactional
    void getAllGerantsByUserIsEqualToSomething() throws Exception {
        // Get already existing entity
        User user = gerant.getUser();
        gerantRepository.saveAndFlush(gerant);
        Long userId = user.getId();
        // Get all the gerantList where user equals to userId
        defaultGerantShouldBeFound("userId.equals=" + userId);

        // Get all the gerantList where user equals to (userId + 1)
        defaultGerantShouldNotBeFound("userId.equals=" + (userId + 1));
    }

    private void defaultGerantFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultGerantShouldBeFound(shouldBeFound);
        defaultGerantShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultGerantShouldBeFound(String filter) throws Exception {
        restGerantMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(gerant.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].prenoms").value(hasItem(DEFAULT_PRENOMS)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)))
            .andExpect(jsonPath("$.[*].telephone").value(hasItem(DEFAULT_TELEPHONE)));

        // Check, that the count call also returns 1
        restGerantMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultGerantShouldNotBeFound(String filter) throws Exception {
        restGerantMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restGerantMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingGerant() throws Exception {
        // Get the gerant
        restGerantMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingGerant() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        long databaseSizeBeforeUpdate = getRepositoryCount();
        gerantSearchRepository.save(gerant);
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(gerantSearchRepository.findAll());

        // Update the gerant
        Gerant updatedGerant = gerantRepository.findById(gerant.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedGerant are not directly saved in db
        em.detach(updatedGerant);
        updatedGerant.nom(UPDATED_NOM).prenoms(UPDATED_PRENOMS).email(UPDATED_EMAIL).telephone(UPDATED_TELEPHONE);
        GerantDTO gerantDTO = gerantMapper.toDto(updatedGerant);

        restGerantMockMvc
            .perform(
                put(ENTITY_API_URL_ID, gerantDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(gerantDTO))
            )
            .andExpect(status().isOk());

        // Validate the Gerant in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedGerantToMatchAllProperties(updatedGerant);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(gerantSearchRepository.findAll());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Gerant> gerantSearchList = Streamable.of(gerantSearchRepository.findAll()).toList();
                Gerant testGerantSearch = gerantSearchList.get(searchDatabaseSizeAfter - 1);

                assertGerantAllPropertiesEquals(testGerantSearch, updatedGerant);
            });
    }

    @Test
    @Transactional
    void putNonExistingGerant() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        gerant.setId(longCount.incrementAndGet());

        // Create the Gerant
        GerantDTO gerantDTO = gerantMapper.toDto(gerant);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restGerantMockMvc
            .perform(
                put(ENTITY_API_URL_ID, gerantDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(gerantDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Gerant in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithIdMismatchGerant() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        gerant.setId(longCount.incrementAndGet());

        // Create the Gerant
        GerantDTO gerantDTO = gerantMapper.toDto(gerant);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGerantMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(gerantDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Gerant in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamGerant() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        gerant.setId(longCount.incrementAndGet());

        // Create the Gerant
        GerantDTO gerantDTO = gerantMapper.toDto(gerant);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGerantMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(gerantDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Gerant in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void partialUpdateGerantWithPatch() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the gerant using partial update
        Gerant partialUpdatedGerant = new Gerant();
        partialUpdatedGerant.setId(gerant.getId());

        partialUpdatedGerant.prenoms(UPDATED_PRENOMS);

        restGerantMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedGerant.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedGerant))
            )
            .andExpect(status().isOk());

        // Validate the Gerant in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertGerantUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedGerant, gerant), getPersistedGerant(gerant));
    }

    @Test
    @Transactional
    void fullUpdateGerantWithPatch() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the gerant using partial update
        Gerant partialUpdatedGerant = new Gerant();
        partialUpdatedGerant.setId(gerant.getId());

        partialUpdatedGerant.nom(UPDATED_NOM).prenoms(UPDATED_PRENOMS).email(UPDATED_EMAIL).telephone(UPDATED_TELEPHONE);

        restGerantMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedGerant.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedGerant))
            )
            .andExpect(status().isOk());

        // Validate the Gerant in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertGerantUpdatableFieldsEquals(partialUpdatedGerant, getPersistedGerant(partialUpdatedGerant));
    }

    @Test
    @Transactional
    void patchNonExistingGerant() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        gerant.setId(longCount.incrementAndGet());

        // Create the Gerant
        GerantDTO gerantDTO = gerantMapper.toDto(gerant);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restGerantMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, gerantDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(gerantDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Gerant in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithIdMismatchGerant() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        gerant.setId(longCount.incrementAndGet());

        // Create the Gerant
        GerantDTO gerantDTO = gerantMapper.toDto(gerant);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGerantMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(gerantDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Gerant in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamGerant() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        gerant.setId(longCount.incrementAndGet());

        // Create the Gerant
        GerantDTO gerantDTO = gerantMapper.toDto(gerant);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGerantMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(gerantDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Gerant in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    @Transactional
    void deleteGerant() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);
        gerantRepository.save(gerant);
        gerantSearchRepository.save(gerant);

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the gerant
        restGerantMockMvc
            .perform(delete(ENTITY_API_URL_ID, gerant.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(gerantSearchRepository.findAll());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    @Transactional
    void searchGerant() throws Exception {
        // Initialize the database
        insertedGerant = gerantRepository.saveAndFlush(gerant);
        gerantSearchRepository.save(gerant);

        // Search the gerant
        restGerantMockMvc
            .perform(get(ENTITY_SEARCH_API_URL + "?query=id:" + gerant.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(gerant.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].prenoms").value(hasItem(DEFAULT_PRENOMS)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)))
            .andExpect(jsonPath("$.[*].telephone").value(hasItem(DEFAULT_TELEPHONE)));
    }

    protected long getRepositoryCount() {
        return gerantRepository.count();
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

    protected Gerant getPersistedGerant(Gerant gerant) {
        return gerantRepository.findById(gerant.getId()).orElseThrow();
    }

    protected void assertPersistedGerantToMatchAllProperties(Gerant expectedGerant) {
        assertGerantAllPropertiesEquals(expectedGerant, getPersistedGerant(expectedGerant));
    }

    protected void assertPersistedGerantToMatchUpdatableProperties(Gerant expectedGerant) {
        assertGerantAllUpdatablePropertiesEquals(expectedGerant, getPersistedGerant(expectedGerant));
    }
}
