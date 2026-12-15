package com.memoire.miabefinance.service.mapper;

import com.memoire.miabefinance.domain.Client;
import com.memoire.miabefinance.domain.Pret;
import com.memoire.miabefinance.domain.Tontine;
import com.memoire.miabefinance.domain.Transaction;
import com.memoire.miabefinance.service.dto.ClientDTO;
import com.memoire.miabefinance.service.dto.PretDTO;
import com.memoire.miabefinance.service.dto.TontineDTO;
import com.memoire.miabefinance.service.dto.TransactionDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Transaction} and its DTO {@link TransactionDTO}.
 */
@Mapper(componentModel = "spring")
public interface TransactionMapper extends EntityMapper<TransactionDTO, Transaction> {
    @Mapping(target = "client", source = "client", qualifiedByName = "clientNom")
    @Mapping(target = "tontine", source = "tontine", qualifiedByName = "tontineNom")
    @Mapping(target = "pret", source = "pret", qualifiedByName = "pretMontant")
    TransactionDTO toDto(Transaction s);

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

    @Named("pretMontant")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "montant", source = "montant")
    PretDTO toDtoPretMontant(Pret pret);
}
