package com.memoire.miabefinance.service.mapper;

import com.memoire.miabefinance.domain.Agent;
import com.memoire.miabefinance.domain.Client;
import com.memoire.miabefinance.domain.DemandeAdhesion;
import com.memoire.miabefinance.domain.Tontine;
import com.memoire.miabefinance.service.dto.AgentDTO;
import com.memoire.miabefinance.service.dto.ClientDTO;
import com.memoire.miabefinance.service.dto.DemandeAdhesionDTO;
import com.memoire.miabefinance.service.dto.TontineDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link DemandeAdhesion} and its DTO {@link DemandeAdhesionDTO}.
 */
@Mapper(componentModel = "spring")
public interface DemandeAdhesionMapper extends EntityMapper<DemandeAdhesionDTO, DemandeAdhesion> {
    @Mapping(target = "client", source = "client", qualifiedByName = "clientNom")
    @Mapping(target = "tontine", source = "tontine", qualifiedByName = "tontineNom")
    @Mapping(target = "agentTraitant", source = "agentTraitant", qualifiedByName = "agentNom")
    DemandeAdhesionDTO toDto(DemandeAdhesion s);

    @Named("clientNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    ClientDTO toDtoClientNom(Client client);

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
}
