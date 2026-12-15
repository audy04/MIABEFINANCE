package com.memoire.miabefinance.service;

import com.memoire.miabefinance.domain.Gerant;
import com.memoire.miabefinance.repository.GerantRepository;
import com.memoire.miabefinance.repository.UserRepository;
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
public class GerantService {

    private static final Logger LOG = LoggerFactory.getLogger(GerantService.class);

    private final GerantRepository gerantRepository;

    private final GerantMapper gerantMapper;

    private final UserRepository userRepository;

    public GerantService(GerantRepository gerantRepository, GerantMapper gerantMapper, UserRepository userRepository) {
        this.gerantRepository = gerantRepository;
        this.gerantMapper = gerantMapper;
        this.userRepository = userRepository;
    }

    public GerantDTO save(GerantDTO gerantDTO) {
        LOG.debug("Request to save Gerant : {}", gerantDTO);
        Gerant gerant = gerantMapper.toEntity(gerantDTO);
        Long userId = gerant.getUser().getId();
        userRepository.findById(userId).ifPresent(gerant::user);
        gerant = gerantRepository.save(gerant);
        return gerantMapper.toDto(gerant);
    }

    public GerantDTO update(GerantDTO gerantDTO) {
        LOG.debug("Request to update Gerant : {}", gerantDTO);
        Gerant gerant = gerantMapper.toEntity(gerantDTO);
        gerant = gerantRepository.save(gerant);
        return gerantMapper.toDto(gerant);
    }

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
                return savedGerant;
            })
            .map(gerantMapper::toDto);
    }

    public Page<GerantDTO> findAllWithEagerRelationships(Pageable pageable) {
        return gerantRepository.findAllWithEagerRelationships(pageable).map(gerantMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<GerantDTO> findOne(Long id) {
        LOG.debug("Request to get Gerant : {}", id);
        return gerantRepository.findOneWithEagerRelationships(id).map(gerantMapper::toDto);
    }

    public void delete(Long id) {
        LOG.debug("Request to delete Gerant : {}", id);
        gerantRepository.deleteById(id);
    }

    /** Recherche dans les champs texte principaux. */
    @Transactional(readOnly = true)
    public Page<GerantDTO> search(String query, Pageable pageable) {
        return gerantRepository.search(likePattern(query), pageable).map(gerantMapper::toDto);
    }

    private static String likePattern(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(java.util.Locale.ROOT);
        return "%" + q.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
    }
}
