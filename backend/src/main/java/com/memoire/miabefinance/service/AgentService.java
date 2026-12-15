package com.memoire.miabefinance.service;

import com.memoire.miabefinance.domain.Agent;
import com.memoire.miabefinance.domain.Authority;
import com.memoire.miabefinance.domain.User;
import com.memoire.miabefinance.repository.AgentRepository;
import com.memoire.miabefinance.repository.AuthorityRepository;
import com.memoire.miabefinance.repository.UserRepository;
import com.memoire.miabefinance.security.AuthoritiesConstants;
import com.memoire.miabefinance.service.dto.AgentDTO;
import com.memoire.miabefinance.service.mapper.AgentMapper;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.memoire.miabefinance.domain.Agent}.
 */
@Service
@Transactional
public class AgentService {

    private static final Logger LOG = LoggerFactory.getLogger(AgentService.class);

    private final AgentRepository agentRepository;

    private final AgentMapper agentMapper;

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuthorityRepository authorityRepository;

    public AgentService(
        AgentRepository agentRepository,
        AgentMapper agentMapper,
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        AuthorityRepository authorityRepository
    ) {
        this.agentRepository = agentRepository;
        this.agentMapper = agentMapper;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authorityRepository = authorityRepository;
    }

    public AgentDTO save(AgentDTO agentDTO) {
        LOG.debug("Request to save Agent : {}", agentDTO);
        Agent agent = agentMapper.toEntity(agentDTO);

        // Créer automatiquement un utilisateur pour l'agent s'il n'en a pas
        if (agent.getUser() == null || agent.getUser().getId() == null) {
            LOG.debug("Creating new user for Agent");

            // Créer le login à partir de l'email ou du nom
            String login = agent.getEmail() != null
                ? agent.getEmail().split("@")[0]
                : (agent.getNom() + "_" + agent.getPrenoms()).toLowerCase().replaceAll("\\s+", "");

            // Vérifier si le login existe déjà, si oui ajouter un suffixe
            String finalLogin = login;
            int suffix = 1;
            while (userRepository.findOneByLogin(finalLogin.toLowerCase()).isPresent()) {
                finalLogin = login + suffix;
                suffix++;
            }

            User newUser = new User();
            newUser.setLogin(finalLogin.toLowerCase());
            newUser.setPassword(passwordEncoder.encode("agent123")); // Mot de passe par défaut
            newUser.setFirstName(agent.getPrenoms());
            newUser.setLastName(agent.getNom());
            newUser.setEmail(agent.getEmail());
            newUser.setActivated(true);
            newUser.setLangKey("fr");

            // Assigner le rôle ROLE_AGENT
            Set<Authority> authorities = new HashSet<>();
            authorityRepository.findById(AuthoritiesConstants.AGENT).ifPresent(authorities::add);
            newUser.setAuthorities(authorities);

            newUser = userRepository.save(newUser);
            agent.setUser(newUser);

            LOG.info("Created new user for Agent with login: {}", finalLogin);
        } else {
            Long userId = agent.getUser().getId();
            userRepository.findById(userId).ifPresent(agent::user);
        }

        agent = agentRepository.save(agent);
        return agentMapper.toDto(agent);
    }

    public AgentDTO update(AgentDTO agentDTO) {
        LOG.debug("Request to update Agent : {}", agentDTO);
        Agent agent = agentMapper.toEntity(agentDTO);
        agent = agentRepository.save(agent);
        return agentMapper.toDto(agent);
    }

    public Optional<AgentDTO> partialUpdate(AgentDTO agentDTO) {
        LOG.debug("Request to partially update Agent : {}", agentDTO);

        return agentRepository
            .findById(agentDTO.getId())
            .map(existingAgent -> {
                agentMapper.partialUpdate(existingAgent, agentDTO);

                return existingAgent;
            })
            .map(agentRepository::save)
            .map(savedAgent -> {
                return savedAgent;
            })
            .map(agentMapper::toDto);
    }

    public Page<AgentDTO> findAllWithEagerRelationships(Pageable pageable) {
        return agentRepository.findAllWithEagerRelationships(pageable).map(agentMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<AgentDTO> findOne(Long id) {
        LOG.debug("Request to get Agent : {}", id);
        return agentRepository.findOneWithEagerRelationships(id).map(agentMapper::toDto);
    }

    public void delete(Long id) {
        LOG.debug("Request to delete Agent : {}", id);
        agentRepository.deleteById(id);
    }

    /** Recherche dans les champs texte principaux. */
    @Transactional(readOnly = true)
    public Page<AgentDTO> search(String query, Pageable pageable) {
        return agentRepository.search(likePattern(query), pageable).map(agentMapper::toDto);
    }

    private static String likePattern(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(java.util.Locale.ROOT);
        return "%" + q.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
    }
}
