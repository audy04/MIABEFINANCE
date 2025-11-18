package com.memoire.miabefinance.service.mapper;

import com.memoire.miabefinance.domain.Client;
import com.memoire.miabefinance.domain.StatutPaiementTontine;
import com.memoire.miabefinance.domain.Tontine;
import com.memoire.miabefinance.service.dto.ClientDTO;
import com.memoire.miabefinance.service.dto.StatutPaiementTontineDTO;
import com.memoire.miabefinance.service.dto.TontineDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link StatutPaiementTontine} and its DTO {@link StatutPaiementTontineDTO}.
 */
@Mapper(componentModel = "spring")
public interface StatutPaiementTontineMapper extends EntityMapper<StatutPaiementTontineDTO, StatutPaiementTontine> {
    @Mapping(target = "client", source = "client", qualifiedByName = "clientNom")
    @Mapping(target = "tontine", source = "tontine", qualifiedByName = "tontineNom")
    StatutPaiementTontineDTO toDto(StatutPaiementTontine s);

    @Named("clientNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    @Mapping(target = "prenoms", source = "prenoms")
    ClientDTO toDtoClientNom(Client client);

    @Named("tontineNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    TontineDTO toDtoTontineNom(Tontine tontine);
}
