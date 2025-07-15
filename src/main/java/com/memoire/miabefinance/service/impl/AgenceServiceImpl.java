package com.memoire.miabefinance.service.impl;

import com.memoire.miabefinance.domain.Agence;
import com.memoire.miabefinance.repository.AgenceRepository;
import com.memoire.miabefinance.repository.search.AgenceSearchRepository;
import com.memoire.miabefinance.service.AgenceService;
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
public class AgenceServiceImpl implements AgenceService {

    private static final Logger LOG = LoggerFactory.getLogger(AgenceServiceImpl.class);

    private final AgenceRepository agenceRepository;

    private final AgenceMapper agenceMapper;

    private final AgenceSearchRepository agenceSearchRepository;

    public AgenceServiceImpl(AgenceRepository agenceRepository, AgenceMapper agenceMapper, AgenceSearchRepository agenceSearchRepository) {
        this.agenceRepository = agenceRepository;
        this.agenceMapper = agenceMapper;
        this.agenceSearchRepository = agenceSearchRepository;
    }

    @Override
    public AgenceDTO save(AgenceDTO agenceDTO) {
        LOG.debug("Request to save Agence : {}", agenceDTO);
        Agence agence = agenceMapper.toEntity(agenceDTO);
        agence = agenceRepository.save(agence);
        agenceSearchRepository.index(agence);
        return agenceMapper.toDto(agence);
    }

    @Override
    public AgenceDTO update(AgenceDTO agenceDTO) {
        LOG.debug("Request to update Agence : {}", agenceDTO);
        Agence agence = agenceMapper.toEntity(agenceDTO);
        agence = agenceRepository.save(agence);
        agenceSearchRepository.index(agence);
        return agenceMapper.toDto(agence);
    }

    @Override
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
                agenceSearchRepository.index(savedAgence);
                return savedAgence;
            })
            .map(agenceMapper::toDto);
    }

    public Page<AgenceDTO> findAllWithEagerRelationships(Pageable pageable) {
        return agenceRepository.findAllWithEagerRelationships(pageable).map(agenceMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AgenceDTO> findOne(Long id) {
        LOG.debug("Request to get Agence : {}", id);
        return agenceRepository.findOneWithEagerRelationships(id).map(agenceMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Agence : {}", id);
        agenceRepository.deleteById(id);
        agenceSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AgenceDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of Agences for query {}", query);
        return agenceSearchRepository.search(query, pageable).map(agenceMapper::toDto);
    }
}
