package com.memoire.miabefinance.service.mapper;

import com.memoire.miabefinance.domain.Agent;
import com.memoire.miabefinance.domain.DemandeSuppression;
import com.memoire.miabefinance.domain.User;
import com.memoire.miabefinance.service.dto.AdminUserDTO;
import com.memoire.miabefinance.service.dto.AgentDTO;
import com.memoire.miabefinance.service.dto.DemandeSuppressionDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link DemandeSuppression} and its DTO {@link DemandeSuppressionDTO}.
 */
@Mapper(componentModel = "spring")
public interface DemandeSuppressionMapper extends EntityMapper<DemandeSuppressionDTO, DemandeSuppression> {
    @Mapping(target = "agentDemandeur", source = "agentDemandeur", qualifiedByName = "agentNom")
    @Mapping(target = "gerantTraitant", ignore = true)
    @Mapping(target = "tontine", ignore = true)
    DemandeSuppressionDTO toDto(DemandeSuppression s);

    @Named("agentNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    AgentDTO toDtoAgentNom(Agent agent);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    AdminUserDTO toDtoUserLogin(User user);
}
