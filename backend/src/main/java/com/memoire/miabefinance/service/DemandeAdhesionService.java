package com.memoire.miabefinance.service;

import com.memoire.miabefinance.domain.DemandeAdhesion;
import com.memoire.miabefinance.repository.DemandeAdhesionRepository;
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
public class DemandeAdhesionService {

    private static final Logger LOG = LoggerFactory.getLogger(DemandeAdhesionService.class);

    private final DemandeAdhesionRepository demandeAdhesionRepository;

    private final DemandeAdhesionMapper demandeAdhesionMapper;

    public DemandeAdhesionService(DemandeAdhesionRepository demandeAdhesionRepository, DemandeAdhesionMapper demandeAdhesionMapper) {
        this.demandeAdhesionRepository = demandeAdhesionRepository;
        this.demandeAdhesionMapper = demandeAdhesionMapper;
    }

    public DemandeAdhesionDTO save(DemandeAdhesionDTO demandeAdhesionDTO) {
        LOG.debug("Request to save DemandeAdhesion : {}", demandeAdhesionDTO);
        DemandeAdhesion demandeAdhesion = demandeAdhesionMapper.toEntity(demandeAdhesionDTO);
        demandeAdhesion = demandeAdhesionRepository.save(demandeAdhesion);
        return demandeAdhesionMapper.toDto(demandeAdhesion);
    }

    public DemandeAdhesionDTO update(DemandeAdhesionDTO demandeAdhesionDTO) {
        LOG.debug("Request to update DemandeAdhesion : {}", demandeAdhesionDTO);
        DemandeAdhesion demandeAdhesion = demandeAdhesionMapper.toEntity(demandeAdhesionDTO);
        demandeAdhesion = demandeAdhesionRepository.save(demandeAdhesion);
        return demandeAdhesionMapper.toDto(demandeAdhesion);
    }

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
                return savedDemandeAdhesion;
            })
            .map(demandeAdhesionMapper::toDto);
    }

    public Page<DemandeAdhesionDTO> findAllWithEagerRelationships(Pageable pageable) {
        return demandeAdhesionRepository.findAllWithEagerRelationships(pageable).map(demandeAdhesionMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<DemandeAdhesionDTO> findOne(Long id) {
        LOG.debug("Request to get DemandeAdhesion : {}", id);
        return demandeAdhesionRepository.findOneWithEagerRelationships(id).map(demandeAdhesionMapper::toDto);
    }

    public void delete(Long id) {
        LOG.debug("Request to delete DemandeAdhesion : {}", id);
        demandeAdhesionRepository.deleteById(id);
    }

    /** Recherche dans les champs texte principaux. */
    @Transactional(readOnly = true)
    public Page<DemandeAdhesionDTO> search(String query, Pageable pageable) {
        return demandeAdhesionRepository.search(likePattern(query), pageable).map(demandeAdhesionMapper::toDto);
    }

    private static String likePattern(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(java.util.Locale.ROOT);
        return "%" + q.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
    }
}
