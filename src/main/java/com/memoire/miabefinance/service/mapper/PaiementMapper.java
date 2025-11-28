package com.memoire.miabefinance.service.mapper;

import com.memoire.miabefinance.domain.Client;
import com.memoire.miabefinance.domain.Paiement;
import com.memoire.miabefinance.domain.Tontine;
import com.memoire.miabefinance.service.dto.PaiementDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Paiement} and its DTO {@link PaiementDTO}.
 */
@Mapper(componentModel = "spring")
public interface PaiementMapper extends EntityMapper<PaiementDTO, Paiement> {
    @Mapping(target = "clientId", source = "client.id")
    @Mapping(target = "clientNom", source = "client.nom")
    @Mapping(target = "clientPrenoms", source = "client.prenoms")
    @Mapping(target = "tontineId", source = "tontine.id")
    @Mapping(target = "tontineNom", source = "tontine.nom")
    PaiementDTO toDto(Paiement s);

    @Mapping(target = "client", source = "clientId", qualifiedByName = "clientId")
    @Mapping(target = "tontine", source = "tontineId", qualifiedByName = "tontineId")
    Paiement toEntity(PaiementDTO paiementDTO);

    @Named("clientId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    default Client clientFromId(Long id) {
        if (id == null) {
            return null;
        }
        Client client = new Client();
        client.setId(id);
        return client;
    }

    @Named("tontineId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    default Tontine tontineFromId(Long id) {
        if (id == null) {
            return null;
        }
        Tontine tontine = new Tontine();
        tontine.setId(id);
        return tontine;
    }
}
