package com.memoire.miabefinance.service.impl;

import com.memoire.miabefinance.domain.Gerant;
import com.memoire.miabefinance.repository.GerantRepository;
import com.memoire.miabefinance.repository.UserRepository;
import com.memoire.miabefinance.repository.search.GerantSearchRepository;
import com.memoire.miabefinance.service.GerantService;
import com.memoire.miabefinance.service.dto.GerantDTO;
import com.memoire.miabefinance.service.mapper.GerantMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.memoire.miabefinance.domain.Gerant}.
 */
@Service
@Transactional
public class GerantServiceImpl implements GerantService {

    private static final Logger LOG = LoggerFactory.getLogger(GerantServiceImpl.class);

    private final GerantRepository gerantRepository;

    private final GerantMapper gerantMapper;

    private final GerantSearchRepository gerantSearchRepository;

    private final UserRepository userRepository;

    public GerantServiceImpl(
        GerantRepository gerantRepository,
        GerantMapper gerantMapper,
        GerantSearchRepository gerantSearchRepository,
        UserRepository userRepository
    ) {
        this.gerantRepository = gerantRepository;
        this.gerantMapper = gerantMapper;
        this.gerantSearchRepository = gerantSearchRepository;
        this.userRepository = userRepository;
    }

    @Override
    public GerantDTO save(GerantDTO gerantDTO) {
        LOG.debug("Request to save Gerant : {}", gerantDTO);
        Gerant gerant = gerantMapper.toEntity(gerantDTO);
        Long userId = gerant.getUser().getId();
        userRepository.findById(userId).ifPresent(gerant::user);
        gerant = gerantRepository.save(gerant);
        gerantSearchRepository.index(gerant);
        return gerantMapper.toDto(gerant);
    }

    @Override
    public GerantDTO update(GerantDTO gerantDTO) {
        LOG.debug("Request to update Gerant : {}", gerantDTO);
        Gerant gerant = gerantMapper.toEntity(gerantDTO);
        gerant = gerantRepository.save(gerant);
        gerantSearchRepository.index(gerant);
        return gerantMapper.toDto(gerant);
    }

    @Override
    public Optional<GerantDTO> partialUpdate(GerantDTO gerantDTO) {
        LOG.debug("Request to partially update Gerant : {}", gerantDTO);

        return gerantRepository
            .findById(gerantDTO.getId())
            .map(existingGerant -> {
                gerantMapper.partialUpdate(existingGerant, gerantDTO);

                return existingGerant;
            })
            .map(gerantRepository::save)
            .map(savedGerant -> {
                gerantSearchRepository.index(savedGerant);
                return savedGerant;
            })
            .map(gerantMapper::toDto);
    }

    public Page<GerantDTO> findAllWithEagerRelationships(Pageable pageable) {
        return gerantRepository.findAllWithEagerRelationships(pageable).map(gerantMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<GerantDTO> findOne(Long id) {
        LOG.debug("Request to get Gerant : {}", id);
        return gerantRepository.findOneWithEagerRelationships(id).map(gerantMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Gerant : {}", id);
        gerantRepository.deleteById(id);
        gerantSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GerantDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of Gerants for query {}", query);
        return gerantSearchRepository.search(query, pageable).map(gerantMapper::toDto);
    }
}
