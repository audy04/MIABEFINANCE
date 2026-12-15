package com.memoire.miabefinance.service;

import com.memoire.miabefinance.domain.HistoriqueSupression;
import com.memoire.miabefinance.repository.HistoriqueSupressionRepository;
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
public class HistoriqueSupressionService {

    private static final Logger LOG = LoggerFactory.getLogger(HistoriqueSupressionService.class);

    private final HistoriqueSupressionRepository historiqueSupressionRepository;

    private final HistoriqueSupressionMapper historiqueSupressionMapper;

    public HistoriqueSupressionService(
        HistoriqueSupressionRepository historiqueSupressionRepository,
        HistoriqueSupressionMapper historiqueSupressionMapper
    ) {
        this.historiqueSupressionRepository = historiqueSupressionRepository;
        this.historiqueSupressionMapper = historiqueSupressionMapper;
    }

    public HistoriqueSupressionDTO save(HistoriqueSupressionDTO historiqueSupressionDTO) {
        LOG.debug("Request to save HistoriqueSupression : {}", historiqueSupressionDTO);
        HistoriqueSupression historiqueSupression = historiqueSupressionMapper.toEntity(historiqueSupressionDTO);
        historiqueSupression = historiqueSupressionRepository.save(historiqueSupression);
        return historiqueSupressionMapper.toDto(historiqueSupression);
    }

    public HistoriqueSupressionDTO update(HistoriqueSupressionDTO historiqueSupressionDTO) {
        LOG.debug("Request to update HistoriqueSupression : {}", historiqueSupressionDTO);
        HistoriqueSupression historiqueSupression = historiqueSupressionMapper.toEntity(historiqueSupressionDTO);
        historiqueSupression = historiqueSupressionRepository.save(historiqueSupression);
        return historiqueSupressionMapper.toDto(historiqueSupression);
    }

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
                return savedHistoriqueSupression;
            })
            .map(historiqueSupressionMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Page<HistoriqueSupressionDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all HistoriqueSupressions");
        return historiqueSupressionRepository.findAll(pageable).map(historiqueSupressionMapper::toDto);
    }

    public Page<HistoriqueSupressionDTO> findAllWithEagerRelationships(Pageable pageable) {
        return historiqueSupressionRepository.findAllWithEagerRelationships(pageable).map(historiqueSupressionMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<HistoriqueSupressionDTO> findOne(Long id) {
        LOG.debug("Request to get HistoriqueSupression : {}", id);
        return historiqueSupressionRepository.findOneWithEagerRelationships(id).map(historiqueSupressionMapper::toDto);
    }

    public void delete(Long id) {
        LOG.debug("Request to delete HistoriqueSupression : {}", id);
        historiqueSupressionRepository.deleteById(id);
    }


    @Transactional(readOnly = true)
    public List<HistoriqueSupressionDTO> findAllOrderByDate() {
        LOG.debug("Request to get all HistoriqueSupressions ordered by date");
        return historiqueSupressionRepository
            .findAllOrderByDateSuppressionDesc()
            .stream()
            .map(historiqueSupressionMapper::toDto)
            .collect(Collectors.toList());
    }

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
