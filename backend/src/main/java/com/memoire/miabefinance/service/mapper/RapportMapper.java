package com.memoire.miabefinance.service.mapper;

import com.memoire.miabefinance.domain.Agent;
import com.memoire.miabefinance.domain.Gerant;
import com.memoire.miabefinance.domain.Rapport;
import com.memoire.miabefinance.service.dto.AgentDTO;
import com.memoire.miabefinance.service.dto.GerantDTO;
import com.memoire.miabefinance.service.dto.RapportDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Rapport} and its DTO {@link RapportDTO}.
 */
@Mapper(componentModel = "spring")
public interface RapportMapper extends EntityMapper<RapportDTO, Rapport> {
    @Mapping(target = "gerant", source = "gerant", qualifiedByName = "gerantNom")
    @Mapping(target = "agent", source = "agent", qualifiedByName = "agentNom")
    RapportDTO toDto(Rapport s);

    @Named("gerantNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    GerantDTO toDtoGerantNom(Gerant gerant);

    @Named("agentNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    AgentDTO toDtoAgentNom(Agent agent);
}
