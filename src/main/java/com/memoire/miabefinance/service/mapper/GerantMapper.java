package com.memoire.miabefinance.service.mapper;

import com.memoire.miabefinance.domain.Gerant;
import com.memoire.miabefinance.domain.User;
import com.memoire.miabefinance.service.dto.GerantDTO;
import com.memoire.miabefinance.service.dto.UserDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Gerant} and its DTO {@link GerantDTO}.
 */
@Mapper(componentModel = "spring")
public interface GerantMapper extends EntityMapper<GerantDTO, Gerant> {
    @Mapping(target = "user", source = "user", qualifiedByName = "userLogin")
    GerantDTO toDto(Gerant s);

    @Named("userLogin")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "login", source = "login")
    UserDTO toDtoUserLogin(User user);
}
