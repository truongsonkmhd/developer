package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.License;
import vn.gov.moit.domain.LicenseHistory;
import vn.gov.moit.domain.User;
import vn.gov.moit.service.dto.LicenseDTO;
import vn.gov.moit.service.dto.LicenseHistoryDTO;
import vn.gov.moit.service.dto.UserDTO;

/**
 * Mapper for the entity {@link LicenseHistory} and its DTO {@link LicenseHistoryDTO}.
 */
@Mapper(componentModel = "spring")
public interface LicenseHistoryMapper extends EntityMapper<LicenseHistoryDTO, LicenseHistory> {
    @Mapping(target = "license", source = "license", qualifiedByName = "licenseId")
    @Mapping(target = "processor", source = "processor", qualifiedByName = "userId")
    LicenseHistoryDTO toDto(LicenseHistory s);

    @Named("licenseId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    LicenseDTO toDtoLicenseId(License license);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }

    // DuowngTora \\
    @Mapping(target = "license", source = "license", qualifiedByName = "licenseIdEntity")
    @Mapping(target = "processor", source = "processor", qualifiedByName = "userIdEntity")
    LicenseHistory toEntity(LicenseHistoryDTO licenseHistoryDTO);

    @Named("licenseIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    License toLicenseId(LicenseDTO licenseDTO);

    @Named("userIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toUserId(UserDTO userDTO);


    @Override
    default void partialUpdate(LicenseHistory entity, LicenseHistoryDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "license", source = "license", qualifiedByName = "licenseIdEntity")
    @Mapping(target = "processor", source = "processor", qualifiedByName = "userIdEntity")
    void customPartialUpdate(@MappingTarget LicenseHistory entity, LicenseHistoryDTO dto);
}
