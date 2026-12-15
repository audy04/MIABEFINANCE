package com.memoire.miabefinance.service;

import com.memoire.miabefinance.domain.Pret;
import com.memoire.miabefinance.repository.PretRepository;
import com.memoire.miabefinance.service.dto.PretDTO;
import com.memoire.miabefinance.service.mapper.PretMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.memoire.miabefinance.domain.Pret}.
 */
@Service
@Transactional
public class PretService {

    private static final Logger LOG = LoggerFactory.getLogger(PretService.class);

    private final PretRepository pretRepository;

    private final PretMapper pretMapper;

    public PretService(PretRepository pretRepository, PretMapper pretMapper) {
        this.pretRepository = pretRepository;
        this.pretMapper = pretMapper;
    }

    public PretDTO save(PretDTO pretDTO) {
        LOG.debug("Request to save Pret : {}", pretDTO);
        Pret pret = pretMapper.toEntity(pretDTO);
        pret = pretRepository.save(pret);
        return pretMapper.toDto(pret);
    }

    public PretDTO update(PretDTO pretDTO) {
        LOG.debug("Request to update Pret : {}", pretDTO);
        Pret pret = pretMapper.toEntity(pretDTO);
        pret = pretRepository.save(pret);
        return pretMapper.toDto(pret);
    }

    public Optional<PretDTO> partialUpdate(PretDTO pretDTO) {
        LOG.debug("Request to partially update Pret : {}", pretDTO);

        return pretRepository
            .findById(pretDTO.getId())
            .map(existingPret -> {
                pretMapper.partialUpdate(existingPret, pretDTO);

                return existingPret;
            })
            .map(pretRepository::save)
            .map(savedPret -> {
                return savedPret;
            })
            .map(pretMapper::toDto);
    }

    public Page<PretDTO> findAllWithEagerRelationships(Pageable pageable) {
        return pretRepository.findAllWithEagerRelationships(pageable).map(pretMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<PretDTO> findOne(Long id) {
        LOG.debug("Request to get Pret : {}", id);
        return pretRepository.findOneWithEagerRelationships(id).map(pretMapper::toDto);
    }

    public void delete(Long id) {
        LOG.debug("Request to delete Pret : {}", id);
        pretRepository.deleteById(id);
    }

    /** Recherche dans les champs texte principaux. */
    @Transactional(readOnly = true)
    public Page<PretDTO> search(String query, Pageable pageable) {
        return pretRepository.search(likePattern(query), pageable).map(pretMapper::toDto);
    }

    private static String likePattern(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(java.util.Locale.ROOT);
        return "%" + q.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
    }
}
