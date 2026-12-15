package com.memoire.miabefinance.service.mapper;

import com.memoire.miabefinance.domain.Agence;
import com.memoire.miabefinance.domain.Agent;
import com.memoire.miabefinance.domain.User;
import com.memoire.miabefinance.service.dto.AgenceDTO;
import com.memoire.miabefinance.service.dto.AgentDTO;
import com.memoire.miabefinance.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Agent} and its DTO {@link AgentDTO}.
 */
@Mapper(componentModel = "spring")
public interface AgentMapper extends EntityMapper<AgentDTO, Agent> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    @Mapping(target = "agence", source = "agence", qualifiedByName = "agenceNom")
    AgentDTO toDto(Agent s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);

    @Named("agenceNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    AgenceDTO toDtoAgenceNom(Agence agence);
}
