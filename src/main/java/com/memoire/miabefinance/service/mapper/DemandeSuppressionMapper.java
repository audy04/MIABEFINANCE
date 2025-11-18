package com.memoire.miabefinance.service.mapper;

import com.memoire.miabefinance.domain.Agent;
import com.memoire.miabefinance.domain.DemandeSuppression;
import com.memoire.miabefinance.domain.Gerant;
import com.memoire.miabefinance.domain.Tontine;
import com.memoire.miabefinance.service.dto.AgentDTO;
import com.memoire.miabefinance.service.dto.DemandeSuppressionDTO;
import com.memoire.miabefinance.service.dto.GerantDTO;
import com.memoire.miabefinance.service.dto.TontineDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link DemandeSuppression} and its DTO {@link DemandeSuppressionDTO}.
 */
@Mapper(componentModel = "spring")
public interface DemandeSuppressionMapper extends EntityMapper<DemandeSuppressionDTO, DemandeSuppression> {
    @Mapping(target = "tontine", source = "tontine", qualifiedByName = "tontineNom")
    @Mapping(target = "agentDemandeur", source = "agentDemandeur", qualifiedByName = "agentNom")
    @Mapping(target = "gerantTraitant", source = "gerantTraitant", qualifiedByName = "gerantNom")
    DemandeSuppressionDTO toDto(DemandeSuppression s);

    @Named("tontineNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    TontineDTO toDtoTontineNom(Tontine tontine);

    @Named("agentNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    AgentDTO toDtoAgentNom(Agent agent);

    @Named("gerantNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    GerantDTO toDtoGerantNom(Gerant gerant);
}
