package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.DrugPrecursor;
import vn.gov.moit.domain.OriginCountry;
import vn.gov.moit.domain.User;
import vn.gov.moit.service.dto.DrugPrecursorDTO;
import vn.gov.moit.service.dto.OriginCountryDTO;
import vn.gov.moit.service.dto.UserDTO;

/**
 * Mapper for the entity {@link DrugPrecursor} and its DTO {@link DrugPrecursorDTO}.
 */
@Mapper(componentModel = "spring")
public interface DrugPrecursorMapper extends EntityMapper<DrugPrecursorDTO, DrugPrecursor> {
    @Mapping(target = "originCountry", source = "originCountry", qualifiedByName = "originCountryId")
    @Mapping(target = "created", source = "created", qualifiedByName = "userId")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userId")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userId")
    DrugPrecursorDTO toDto(DrugPrecursor dto);

    @Named("originCountryId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OriginCountryDTO toDtoOriginCountryId(OriginCountry originCountry);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }

    // DuowngTora \\

    @Mapping(target = "originCountry", source = "originCountry", qualifiedByName = "originCountryIdEntity")
    @Mapping(target = "created", source = "created", qualifiedByName = "userIdEntity")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userIdEntity")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userIdEntity")
    DrugPrecursor toEntity(DrugPrecursorDTO dto);

    @Named("originCountryIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OriginCountry toOriginCountryId(OriginCountryDTO originCountryDto);

    @Named("userIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toUserId(UserDTO userDto);

    @Override
    default void partialUpdate(DrugPrecursor entity, DrugPrecursorDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "originCountry", source = "originCountry", qualifiedByName = "originCountryIdEntity")
    @Mapping(target = "created", source = "created", qualifiedByName = "userIdEntity")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userIdEntity")
    @Mapping(target = "deleted", source = "deleted", qualifiedByName = "userIdEntity")
    void customPartialUpdate(@MappingTarget DrugPrecursor entity, DrugPrecursorDTO dto);
}
