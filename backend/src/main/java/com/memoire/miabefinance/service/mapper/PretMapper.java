package com.memoire.miabefinance.service.mapper;

import com.memoire.miabefinance.domain.Agent;
import com.memoire.miabefinance.domain.Client;
import com.memoire.miabefinance.domain.Pret;
import com.memoire.miabefinance.service.dto.AgentDTO;
import com.memoire.miabefinance.service.dto.ClientDTO;
import com.memoire.miabefinance.service.dto.PretDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Pret} and its DTO {@link PretDTO}.
 */
@Mapper(componentModel = "spring")
public interface PretMapper extends EntityMapper<PretDTO, Pret> {
    @Mapping(target = "client", source = "client", qualifiedByName = "clientNom")
    @Mapping(target = "agent", source = "agent", qualifiedByName = "agentNom")
    PretDTO toDto(Pret s);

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
    @Mapping(target = "prenoms", source = "prenoms")
    AgentDTO toDtoAgentNom(Agent agent);
}
