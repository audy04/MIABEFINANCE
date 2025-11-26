package com.memoire.miabefinance.service.mapper;

import com.memoire.miabefinance.domain.Agent;
import com.memoire.miabefinance.domain.Gerant;
import com.memoire.miabefinance.domain.HistoriqueSupression;
import com.memoire.miabefinance.service.dto.AgentDTO;
import com.memoire.miabefinance.service.dto.GerantDTO;
import com.memoire.miabefinance.service.dto.HistoriqueSupressionDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link HistoriqueSupression} and its DTO {@link HistoriqueSupressionDTO}.
 */
@Mapper(componentModel = "spring")
public interface HistoriqueSupressionMapper extends EntityMapper<HistoriqueSupressionDTO, HistoriqueSupression> {
    @Mapping(target = "agentDemandeur", source = "agentDemandeur", qualifiedByName = "agentId")
    @Mapping(target = "gerantValidateur", source = "gerantValidateur", qualifiedByName = "gerantId")
    HistoriqueSupressionDTO toDto(HistoriqueSupression s);

    @Named("agentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    @Mapping(target = "prenoms", source = "prenoms")
    AgentDTO toDtoAgentId(Agent agent);

    @Named("gerantId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    @Mapping(target = "prenoms", source = "prenoms")
    GerantDTO toDtoGerantId(Gerant gerant);
}
