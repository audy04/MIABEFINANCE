package com.memoire.miabefinance.service.mapper;

import com.memoire.miabefinance.domain.Agent;
import com.memoire.miabefinance.domain.Client;
import com.memoire.miabefinance.domain.DemandeDesactivationClient;
import com.memoire.miabefinance.domain.Gerant;
import com.memoire.miabefinance.service.dto.AgentDTO;
import com.memoire.miabefinance.service.dto.ClientDTO;
import com.memoire.miabefinance.service.dto.DemandeDesactivationClientDTO;
import com.memoire.miabefinance.service.dto.GerantDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link DemandeDesactivationClient} and its DTO {@link DemandeDesactivationClientDTO}.
 */
@Mapper(componentModel = "spring")
public interface DemandeDesactivationClientMapper extends EntityMapper<DemandeDesactivationClientDTO, DemandeDesactivationClient> {
    @Mapping(target = "client", source = "client", qualifiedByName = "clientNom")
    @Mapping(target = "agentDemandeur", source = "agentDemandeur", qualifiedByName = "agentNom")
    @Mapping(target = "gerantTraitant", source = "gerantTraitant", qualifiedByName = "gerantNom")
    DemandeDesactivationClientDTO toDto(DemandeDesactivationClient s);

    @Named("clientNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    @Mapping(target = "prenoms", source = "prenoms")
    ClientDTO toDtoClientNom(Client client);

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
