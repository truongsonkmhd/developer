package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.Terms;
import vn.gov.moit.domain.User;
import vn.gov.moit.service.dto.TermsDTO;
import vn.gov.moit.service.dto.UserDTO;

/**
 * Mapper for the entity {@link Terms} and its DTO {@link TermsDTO}.
 */
@Mapper(componentModel = "spring")
public interface TermsMapper extends EntityMapper<TermsDTO, Terms> {
    @Mapping(target = "created", source = "created", qualifiedByName = "userId")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userId")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userId")
    @Mapping(target = "syncNSWUser", source = "syncNSWUser", qualifiedByName = "userId")
    TermsDTO toDto(Terms s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }

    // DuowngTora \\

    @Mapping(target = "created", source = "created", qualifiedByName = "userIdEntity")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userIdEntity")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userIdEntity")
    @Mapping(target = "syncNSWUser", source = "syncNSWUser", qualifiedByName = "userIdEntity")
    Terms toEntity(TermsDTO dto);

    @Named("userIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toUserId(UserDTO userDto);

    @Override
    default void partialUpdate(Terms entity, TermsDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "created", source = "created", qualifiedByName = "userIdEntity")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userIdEntity")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userIdEntity")
    @Mapping(target = "syncNSWUser", source = "syncNSWUser", qualifiedByName = "userIdEntity")
    void customPartialUpdate(@MappingTarget Terms entity, TermsDTO dto);
}
