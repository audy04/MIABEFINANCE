package com.memoire.miabefinance.service;

import com.memoire.miabefinance.domain.Agence;
import com.memoire.miabefinance.repository.AgenceRepository;
import com.memoire.miabefinance.service.dto.AgenceDTO;
import com.memoire.miabefinance.service.mapper.AgenceMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.memoire.miabefinance.domain.Agence}.
 */
@Service
@Transactional
public class AgenceService {

    private static final Logger LOG = LoggerFactory.getLogger(AgenceService.class);

    private final AgenceRepository agenceRepository;

    private final AgenceMapper agenceMapper;

    public AgenceService(AgenceRepository agenceRepository, AgenceMapper agenceMapper) {
        this.agenceRepository = agenceRepository;
        this.agenceMapper = agenceMapper;
    }

    public AgenceDTO save(AgenceDTO agenceDTO) {
        LOG.debug("Request to save Agence : {}", agenceDTO);
        Agence agence = agenceMapper.toEntity(agenceDTO);
        agence = agenceRepository.save(agence);
        return agenceMapper.toDto(agence);
    }

    public AgenceDTO update(AgenceDTO agenceDTO) {
        LOG.debug("Request to update Agence : {}", agenceDTO);
        Agence agence = agenceMapper.toEntity(agenceDTO);
        agence = agenceRepository.save(agence);
        return agenceMapper.toDto(agence);
    }

    public Optional<AgenceDTO> partialUpdate(AgenceDTO agenceDTO) {
        LOG.debug("Request to partially update Agence : {}", agenceDTO);

        return agenceRepository
            .findById(agenceDTO.getId())
            .map(existingAgence -> {
                agenceMapper.partialUpdate(existingAgence, agenceDTO);

                return existingAgence;
            })
            .map(agenceRepository::save)
            .map(savedAgence -> {
                return savedAgence;
            })
            .map(agenceMapper::toDto);
    }

    public Page<AgenceDTO> findAllWithEagerRelationships(Pageable pageable) {
        return agenceRepository.findAllWithEagerRelationships(pageable).map(agenceMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<AgenceDTO> findOne(Long id) {
        LOG.debug("Request to get Agence : {}", id);
        return agenceRepository.findOneWithEagerRelationships(id).map(agenceMapper::toDto);
    }

    public void delete(Long id) {
        LOG.debug("Request to delete Agence : {}", id);
        agenceRepository.deleteById(id);
    }

    /** Recherche dans les champs texte principaux. */
    @Transactional(readOnly = true)
    public Page<AgenceDTO> search(String query, Pageable pageable) {
        return agenceRepository.search(likePattern(query), pageable).map(agenceMapper::toDto);
    }

    private static String likePattern(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(java.util.Locale.ROOT);
        return "%" + q.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
    }
}
