package com.memoire.miabefinance.service.mapper;

import com.memoire.miabefinance.domain.Agence;
import com.memoire.miabefinance.domain.Gerant;
import com.memoire.miabefinance.service.dto.AgenceDTO;
import com.memoire.miabefinance.service.dto.GerantDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Agence} and its DTO {@link AgenceDTO}.
 */
@Mapper(componentModel = "spring")
public interface AgenceMapper extends EntityMapper<AgenceDTO, Agence> {
    @Mapping(target = "gerant", source = "gerant", qualifiedByName = "gerantNom")
    AgenceDTO toDto(Agence s);

    @Named("gerantNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    GerantDTO toDtoGerantNom(Gerant gerant);
}
