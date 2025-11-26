package com.memoire.miabefinance.service.impl;

import com.memoire.miabefinance.domain.Tontine;
import com.memoire.miabefinance.repository.TontineRepository;
import com.memoire.miabefinance.repository.search.TontineSearchRepository;
import com.memoire.miabefinance.service.TontineService;
import com.memoire.miabefinance.service.dto.TontineDTO;
import com.memoire.miabefinance.service.mapper.TontineMapper;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.memoire.miabefinance.domain.Tontine}.
 */
@Service
@Transactional
public class TontineServiceImpl implements TontineService {

    private static final Logger LOG = LoggerFactory.getLogger(TontineServiceImpl.class);

    private final TontineRepository tontineRepository;

    private final TontineMapper tontineMapper;

    private final TontineSearchRepository tontineSearchRepository;

    public TontineServiceImpl(
        TontineRepository tontineRepository,
        TontineMapper tontineMapper,
        TontineSearchRepository tontineSearchRepository
    ) {
        this.tontineRepository = tontineRepository;
        this.tontineMapper = tontineMapper;
        this.tontineSearchRepository = tontineSearchRepository;
    }

    @Override
    public TontineDTO save(TontineDTO tontineDTO) {
        LOG.debug("Request to save Tontine : {}", tontineDTO);
        Tontine tontine = tontineMapper.toEntity(tontineDTO);
        tontine = tontineRepository.save(tontine);
        tontineSearchRepository.index(tontine);
        return tontineMapper.toDto(tontine);
    }

    @Override
    public TontineDTO update(TontineDTO tontineDTO) {
        LOG.debug("Request to update Tontine : {}", tontineDTO);
        Tontine tontine = tontineMapper.toEntity(tontineDTO);
        tontine = tontineRepository.save(tontine);
        tontineSearchRepository.index(tontine);
        return tontineMapper.toDto(tontine);
    }

    @Override
    public Optional<TontineDTO> partialUpdate(TontineDTO tontineDTO) {
        LOG.debug("Request to partially update Tontine : {}", tontineDTO);

        return tontineRepository
            .findById(tontineDTO.getId())
            .map(existingTontine -> {
                tontineMapper.partialUpdate(existingTontine, tontineDTO);

                return existingTontine;
            })
            .map(tontineRepository::save)
            .map(savedTontine -> {
                tontineSearchRepository.index(savedTontine);
                return savedTontine;
            })
            .map(tontineMapper::toDto);
    }

    public Page<TontineDTO> findAllWithEagerRelationships(Pageable pageable) {
        return tontineRepository.findAllWithEagerRelationships(pageable).map(tontineMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TontineDTO> findOne(Long id) {
        LOG.debug("Request to get Tontine : {}", id);
        return tontineRepository.findOneWithEagerRelationships(id).map(tontineMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Tontine : {}", id);
        tontineRepository.deleteById(id);
        tontineSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TontineDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of Tontines for query {}", query);
        return tontineSearchRepository.search(query, pageable).map(tontineMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TontineDTO> findDemandesSuppressionEnAttente() {
        LOG.debug("Request to get all Tontines with pending deletion requests");
        return tontineRepository
            .findByDemandeSuppressionEnvoyeeAndSuppressionApprouveeIsNull(true)
            .stream()
            .map(tontineMapper::toDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TontineDTO> findHistoriqueSuppressionDemandes() {
        LOG.debug("Request to get all deletion requests history");
        return tontineRepository.findByDemandeSuppressionEnvoyee(true).stream().map(tontineMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TontineDTO> findSuppressionsApprouveesEnAttente() {
        LOG.debug("Request to get all Tontines with approved deletion requests pending agent validation");
        return tontineRepository
            .findByDemandeSuppressionEnvoyeeAndSuppressionApprouvee(true, true)
            .stream()
            .map(tontineMapper::toDto)
            .collect(Collectors.toList());
    }
}
