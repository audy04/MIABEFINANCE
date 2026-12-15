package com.memoire.miabefinance.service;

import com.memoire.miabefinance.domain.Authority;
import com.memoire.miabefinance.domain.Client;
import com.memoire.miabefinance.domain.User;
import com.memoire.miabefinance.repository.ClientRepository;
import com.memoire.miabefinance.repository.UserRepository;
import com.memoire.miabefinance.security.AuthoritiesConstants;
import com.memoire.miabefinance.service.dto.ClientDTO;
import com.memoire.miabefinance.service.mapper.ClientMapper;
import java.util.HashSet;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ClientService {

    private static final Logger LOG = LoggerFactory.getLogger(ClientService.class);

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;
    private final UserRepository userRepository;

    public ClientService(ClientRepository clientRepository, ClientMapper clientMapper, UserRepository userRepository) {
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
        this.userRepository = userRepository;
    }

    public ClientDTO save(ClientDTO clientDTO) {
        LOG.debug("Request to save Client : {}", clientDTO);
        final Client client = clientMapper.toEntity(clientDTO);

        Long userId = client.getUser().getId();
        userRepository
            .findById(userId)
            .ifPresent(user -> {
                // Assigner le rôle ROLE_CLIENT s’il ne l’a pas déjà
                if (user.getAuthorities().stream().noneMatch(auth -> AuthoritiesConstants.CLIENT.equals(auth.getName()))) {
                    Authority clientAuthority = new Authority();
                    clientAuthority.setName(AuthoritiesConstants.CLIENT);

                    if (user.getAuthorities() == null) {
                        user.setAuthorities(new HashSet<>());
                    }
                    user.getAuthorities().add(clientAuthority);
                    userRepository.save(user);
                }

                client.user(user);
            });

        Client savedClient = clientRepository.save(client);
        return clientMapper.toDto(savedClient);
    }

    public ClientDTO update(ClientDTO clientDTO) {
        LOG.debug("Request to update Client : {}", clientDTO);
        Client client = clientMapper.toEntity(clientDTO);
        client = clientRepository.save(client);
        return clientMapper.toDto(client);
    }

    public Optional<ClientDTO> partialUpdate(ClientDTO clientDTO) {
        LOG.debug("Request to partially update Client : {}", clientDTO);

        return clientRepository
            .findById(clientDTO.getId())
            .map(existingClient -> {
                clientMapper.partialUpdate(existingClient, clientDTO);
                return existingClient;
            })
            .map(clientRepository::save)
            .map(savedClient -> {
                return savedClient;
            })
            .map(clientMapper::toDto);
    }

    public Page<ClientDTO> findAllWithEagerRelationships(Pageable pageable) {
        return clientRepository.findAllWithEagerRelationships(pageable).map(clientMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<ClientDTO> findOne(Long id) {
        LOG.debug("Request to get Client : {}", id);
        return clientRepository.findOneWithEagerRelationships(id).map(clientMapper::toDto);
    }

    public void delete(Long id) {
        LOG.debug("Request to delete Client : {}", id);
        clientRepository.deleteById(id);
    }

    /** Recherche dans les champs texte principaux. */
    @Transactional(readOnly = true)
    public Page<ClientDTO> search(String query, Pageable pageable) {
        return clientRepository.search(likePattern(query), pageable).map(clientMapper::toDto);
    }

    private static String likePattern(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(java.util.Locale.ROOT);
        return "%" + q.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
    }
}
