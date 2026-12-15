package com.memoire.miabefinance.service.mapper;

import com.memoire.miabefinance.domain.Agence;
import com.memoire.miabefinance.domain.Client;
import com.memoire.miabefinance.domain.Tontine;
import com.memoire.miabefinance.service.dto.AgenceDTO;
import com.memoire.miabefinance.service.dto.ClientDTO;
import com.memoire.miabefinance.service.dto.TontineDTO;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Tontine} and its DTO {@link TontineDTO}.
 */
@Mapper(componentModel = "spring", uses = { AgentMapper.class, GerantMapper.class })
public interface TontineMapper extends EntityMapper<TontineDTO, Tontine> {
    @Mapping(target = "agence", source = "agence", qualifiedByName = "agenceCodeAgence")
    @Mapping(target = "clients", source = "clients", qualifiedByName = "clientNomSet")
    @Mapping(target = "agentDemandeurSuppression", source = "agentDemandeurSuppression")
    @Mapping(target = "gerantValidateur", source = "gerantValidateur")
    TontineDTO toDto(Tontine s);

    @Mapping(target = "removeClients", ignore = true)
    Tontine toEntity(TontineDTO tontineDTO);

    @Named("agenceCodeAgence")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "codeAgence", source = "codeAgence")
    AgenceDTO toDtoAgenceCodeAgence(Agence agence);

    @Named("clientNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    ClientDTO toDtoClientNom(Client client);

    @Named("clientNomSet")
    default Set<ClientDTO> toDtoClientNomSet(Set<Client> client) {
        return client.stream().map(this::toDtoClientNom).collect(Collectors.toSet());
    }
}
