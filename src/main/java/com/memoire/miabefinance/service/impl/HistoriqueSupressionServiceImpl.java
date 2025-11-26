package com.memoire.miabefinance.service.impl;

import com.memoire.miabefinance.domain.HistoriqueSupression;
import com.memoire.miabefinance.repository.HistoriqueSupressionRepository;
import com.memoire.miabefinance.repository.search.HistoriqueSupressionSearchRepository;
import com.memoire.miabefinance.service.HistoriqueSupressionService;
import com.memoire.miabefinance.service.dto.HistoriqueSupressionDTO;
import com.memoire.miabefinance.service.mapper.HistoriqueSupressionMapper;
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
 * Service Implementation for managing {@link com.memoire.miabefinance.domain.HistoriqueSupression}.
 */
@Service
@Transactional
public class HistoriqueSupressionServiceImpl implements HistoriqueSupressionService {

    private static final Logger LOG = LoggerFactory.getLogger(HistoriqueSupressionServiceImpl.class);

    private final HistoriqueSupressionRepository historiqueSupressionRepository;

    private final HistoriqueSupressionMapper historiqueSupressionMapper;

    private final HistoriqueSupressionSearchRepository historiqueSupressionSearchRepository;

    public HistoriqueSupressionServiceImpl(
        HistoriqueSupressionRepository historiqueSupressionRepository,
        HistoriqueSupressionMapper historiqueSupressionMapper,
        HistoriqueSupressionSearchRepository historiqueSupressionSearchRepository
    ) {
        this.historiqueSupressionRepository = historiqueSupressionRepository;
        this.historiqueSupressionMapper = historiqueSupressionMapper;
        this.historiqueSupressionSearchRepository = historiqueSupressionSearchRepository;
    }

    @Override
    public HistoriqueSupressionDTO save(HistoriqueSupressionDTO historiqueSupressionDTO) {
        LOG.debug("Request to save HistoriqueSupression : {}", historiqueSupressionDTO);
        HistoriqueSupression historiqueSupression = historiqueSupressionMapper.toEntity(historiqueSupressionDTO);
        historiqueSupression = historiqueSupressionRepository.save(historiqueSupression);
        historiqueSupressionSearchRepository.index(historiqueSupression);
        return historiqueSupressionMapper.toDto(historiqueSupression);
    }

    @Override
    public HistoriqueSupressionDTO update(HistoriqueSupressionDTO historiqueSupressionDTO) {
        LOG.debug("Request to update HistoriqueSupression : {}", historiqueSupressionDTO);
        HistoriqueSupression historiqueSupression = historiqueSupressionMapper.toEntity(historiqueSupressionDTO);
        historiqueSupression = historiqueSupressionRepository.save(historiqueSupression);
        historiqueSupressionSearchRepository.index(historiqueSupression);
        return historiqueSupressionMapper.toDto(historiqueSupression);
    }

    @Override
    public Optional<HistoriqueSupressionDTO> partialUpdate(HistoriqueSupressionDTO historiqueSupressionDTO) {
        LOG.debug("Request to partially update HistoriqueSupression : {}", historiqueSupressionDTO);

        return historiqueSupressionRepository
            .findById(historiqueSupressionDTO.getId())
            .map(existingHistoriqueSupression -> {
                historiqueSupressionMapper.partialUpdate(existingHistoriqueSupression, historiqueSupressionDTO);
                return existingHistoriqueSupression;
            })
            .map(historiqueSupressionRepository::save)
            .map(savedHistoriqueSupression -> {
                historiqueSupressionSearchRepository.index(savedHistoriqueSupression);
                return savedHistoriqueSupression;
            })
            .map(historiqueSupressionMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<HistoriqueSupressionDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all HistoriqueSupressions");
        return historiqueSupressionRepository.findAll(pageable).map(historiqueSupressionMapper::toDto);
    }

    @Override
    public Page<HistoriqueSupressionDTO> findAllWithEagerRelationships(Pageable pageable) {
        return historiqueSupressionRepository.findAllWithEagerRelationships(pageable).map(historiqueSupressionMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<HistoriqueSupressionDTO> findOne(Long id) {
        LOG.debug("Request to get HistoriqueSupression : {}", id);
        return historiqueSupressionRepository.findOneWithEagerRelationships(id).map(historiqueSupressionMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete HistoriqueSupression : {}", id);
        historiqueSupressionRepository.deleteById(id);
        historiqueSupressionSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<HistoriqueSupressionDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of HistoriqueSupressions for query {}", query);
        return historiqueSupressionSearchRepository.search(query, pageable).map(historiqueSupressionMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HistoriqueSupressionDTO> findAllOrderByDate() {
        LOG.debug("Request to get all HistoriqueSupressions ordered by date");
        return historiqueSupressionRepository
            .findAllOrderByDateSuppressionDesc()
            .stream()
            .map(historiqueSupressionMapper::toDto)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<HistoriqueSupressionDTO> findByAgentId(Long agentId) {
        LOG.debug("Request to get HistoriqueSupressions for agent : {}", agentId);
        return historiqueSupressionRepository
            .findByAgentDemandeurIdOrderByDateSuppressionDesc(agentId)
            .stream()
            .map(historiqueSupressionMapper::toDto)
            .collect(Collectors.toList());
    }
}
