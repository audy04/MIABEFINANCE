package com.memoire.miabefinance.service.impl;

import com.memoire.miabefinance.domain.DemandeAdhesion;
import com.memoire.miabefinance.repository.DemandeAdhesionRepository;
import com.memoire.miabefinance.repository.search.DemandeAdhesionSearchRepository;
import com.memoire.miabefinance.service.DemandeAdhesionService;
import com.memoire.miabefinance.service.dto.DemandeAdhesionDTO;
import com.memoire.miabefinance.service.mapper.DemandeAdhesionMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.memoire.miabefinance.domain.DemandeAdhesion}.
 */
@Service
@Transactional
public class DemandeAdhesionServiceImpl implements DemandeAdhesionService {

    private static final Logger LOG = LoggerFactory.getLogger(DemandeAdhesionServiceImpl.class);

    private final DemandeAdhesionRepository demandeAdhesionRepository;

    private final DemandeAdhesionMapper demandeAdhesionMapper;

    private final DemandeAdhesionSearchRepository demandeAdhesionSearchRepository;

    public DemandeAdhesionServiceImpl(
        DemandeAdhesionRepository demandeAdhesionRepository,
        DemandeAdhesionMapper demandeAdhesionMapper,
        DemandeAdhesionSearchRepository demandeAdhesionSearchRepository
    ) {
        this.demandeAdhesionRepository = demandeAdhesionRepository;
        this.demandeAdhesionMapper = demandeAdhesionMapper;
        this.demandeAdhesionSearchRepository = demandeAdhesionSearchRepository;
    }

    @Override
    public DemandeAdhesionDTO save(DemandeAdhesionDTO demandeAdhesionDTO) {
        LOG.debug("Request to save DemandeAdhesion : {}", demandeAdhesionDTO);
        DemandeAdhesion demandeAdhesion = demandeAdhesionMapper.toEntity(demandeAdhesionDTO);
        demandeAdhesion = demandeAdhesionRepository.save(demandeAdhesion);
        demandeAdhesionSearchRepository.index(demandeAdhesion);
        return demandeAdhesionMapper.toDto(demandeAdhesion);
    }

    @Override
    public DemandeAdhesionDTO update(DemandeAdhesionDTO demandeAdhesionDTO) {
        LOG.debug("Request to update DemandeAdhesion : {}", demandeAdhesionDTO);
        DemandeAdhesion demandeAdhesion = demandeAdhesionMapper.toEntity(demandeAdhesionDTO);
        demandeAdhesion = demandeAdhesionRepository.save(demandeAdhesion);
        demandeAdhesionSearchRepository.index(demandeAdhesion);
        return demandeAdhesionMapper.toDto(demandeAdhesion);
    }

    @Override
    public Optional<DemandeAdhesionDTO> partialUpdate(DemandeAdhesionDTO demandeAdhesionDTO) {
        LOG.debug("Request to partially update DemandeAdhesion : {}", demandeAdhesionDTO);

        return demandeAdhesionRepository
            .findById(demandeAdhesionDTO.getId())
            .map(existingDemandeAdhesion -> {
                demandeAdhesionMapper.partialUpdate(existingDemandeAdhesion, demandeAdhesionDTO);

                return existingDemandeAdhesion;
            })
            .map(demandeAdhesionRepository::save)
            .map(savedDemandeAdhesion -> {
                demandeAdhesionSearchRepository.index(savedDemandeAdhesion);
                return savedDemandeAdhesion;
            })
            .map(demandeAdhesionMapper::toDto);
    }

    public Page<DemandeAdhesionDTO> findAllWithEagerRelationships(Pageable pageable) {
        return demandeAdhesionRepository.findAllWithEagerRelationships(pageable).map(demandeAdhesionMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DemandeAdhesionDTO> findOne(Long id) {
        LOG.debug("Request to get DemandeAdhesion : {}", id);
        return demandeAdhesionRepository.findOneWithEagerRelationships(id).map(demandeAdhesionMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete DemandeAdhesion : {}", id);
        demandeAdhesionRepository.deleteById(id);
        demandeAdhesionSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DemandeAdhesionDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of DemandeAdhesions for query {}", query);
        return demandeAdhesionSearchRepository.search(query, pageable).map(demandeAdhesionMapper::toDto);
    }
}
