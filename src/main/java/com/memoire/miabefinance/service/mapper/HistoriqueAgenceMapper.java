package com.memoire.miabefinance.service.mapper;

import com.memoire.miabefinance.domain.Agence;
import com.memoire.miabefinance.domain.HistoriqueAgence;
import com.memoire.miabefinance.domain.User;
import com.memoire.miabefinance.service.dto.AdminUserDTO;
import com.memoire.miabefinance.service.dto.AgenceDTO;
import com.memoire.miabefinance.service.dto.HistoriqueAgenceDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link HistoriqueAgence} and its DTO {@link HistoriqueAgenceDTO}.
 */
@Mapper(componentModel = "spring")
public interface HistoriqueAgenceMapper extends EntityMapper<HistoriqueAgenceDTO, HistoriqueAgence> {
    @Mapping(target = "agence", source = "agence", qualifiedByName = "agenceNom")
    @Mapping(target = "utilisateur", source = "utilisateur", qualifiedByName = "userLogin")
    HistoriqueAgenceDTO toDto(HistoriqueAgence s);

    @Override
    @Mapping(target = "utilisateur", ignore = true)
    HistoriqueAgence toEntity(HistoriqueAgenceDTO dto);

    @Override
    @Mapping(target = "utilisateur", ignore = true)
    void partialUpdate(@MappingTarget HistoriqueAgence entity, HistoriqueAgenceDTO dto);

    @Named("agenceNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    AgenceDTO toDtoAgenceNom(Agence agence);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    AdminUserDTO toDtoUserLogin(User user);
}
