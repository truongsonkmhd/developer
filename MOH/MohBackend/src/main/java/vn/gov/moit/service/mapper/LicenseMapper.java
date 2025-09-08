package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.License;
import vn.gov.moit.domain.User;
import vn.gov.moit.service.dto.LicenseDTO;
import vn.gov.moit.service.dto.UserDTO;

/**
 * Mapper for the entity {@link License} and its DTO {@link LicenseDTO}.
 */
@Mapper(componentModel = "spring")
public interface LicenseMapper extends EntityMapper<LicenseDTO, License> {
    @Mapping(target = "issuedBy", source = "issuedBy", qualifiedByName = "userId")
    @Mapping(target = "created", source = "created", qualifiedByName = "userId")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userId")
    LicenseDTO toDto(License s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }

    // DuowngTora
    @Mapping(target = "issuedBy", source = "issuedBy", qualifiedByName = "userIdEntity")
    @Mapping(target = "created", source = "created", qualifiedByName = "userIdEntity")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userIdEntity")
    License toEntity(LicenseDTO licenseDTO);

    @Named("userIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toUserId(UserDTO userDTO);


    @Override
    default void partialUpdate(License entity, LicenseDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "issuedBy", source = "issuedBy", qualifiedByName = "userIdEntity")
    @Mapping(target = "created", source = "created", qualifiedByName = "userIdEntity")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userIdEntity")
    void customPartialUpdate(@MappingTarget License entity, LicenseDTO dto);
}
