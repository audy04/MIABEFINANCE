package com.memoire.miabefinance.service.impl;

import com.memoire.miabefinance.domain.Pret;
import com.memoire.miabefinance.repository.PretRepository;
import com.memoire.miabefinance.repository.search.PretSearchRepository;
import com.memoire.miabefinance.service.PretService;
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
public class PretServiceImpl implements PretService {

    private static final Logger LOG = LoggerFactory.getLogger(PretServiceImpl.class);

    private final PretRepository pretRepository;

    private final PretMapper pretMapper;

    private final PretSearchRepository pretSearchRepository;

    public PretServiceImpl(PretRepository pretRepository, PretMapper pretMapper, PretSearchRepository pretSearchRepository) {
        this.pretRepository = pretRepository;
        this.pretMapper = pretMapper;
        this.pretSearchRepository = pretSearchRepository;
    }

    @Override
    public PretDTO save(PretDTO pretDTO) {
        LOG.debug("Request to save Pret : {}", pretDTO);
        Pret pret = pretMapper.toEntity(pretDTO);
        pret = pretRepository.save(pret);
        pretSearchRepository.index(pret);
        return pretMapper.toDto(pret);
    }

    @Override
    public PretDTO update(PretDTO pretDTO) {
        LOG.debug("Request to update Pret : {}", pretDTO);
        Pret pret = pretMapper.toEntity(pretDTO);
        pret = pretRepository.save(pret);
        pretSearchRepository.index(pret);
        return pretMapper.toDto(pret);
    }

    @Override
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
                pretSearchRepository.index(savedPret);
                return savedPret;
            })
            .map(pretMapper::toDto);
    }

    public Page<PretDTO> findAllWithEagerRelationships(Pageable pageable) {
        return pretRepository.findAllWithEagerRelationships(pageable).map(pretMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PretDTO> findOne(Long id) {
        LOG.debug("Request to get Pret : {}", id);
        return pretRepository.findOneWithEagerRelationships(id).map(pretMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Pret : {}", id);
        pretRepository.deleteById(id);
        pretSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PretDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of Prets for query {}", query);
        return pretSearchRepository.search(query, pageable).map(pretMapper::toDto);
    }
}
