package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.SignatureInformation;
import vn.gov.moit.domain.User;
import vn.gov.moit.service.dto.SignatureInformationDTO;
import vn.gov.moit.service.dto.UserDTO;

/**
 * Mapper for the entity {@link SignatureInformation} and its DTO {@link SignatureInformationDTO}.
 */
@Mapper(componentModel = "spring")
public interface SignatureInformationMapper extends EntityMapper<SignatureInformationDTO, SignatureInformation> {
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "user", source = "user", qualifiedByName = "userId")
    SignatureInformationDTO toDto(SignatureInformation s);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }

    // DuowngTora

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "user", source = "user", qualifiedByName = "userIdEntity")
    SignatureInformation toEntity(SignatureInformationDTO dto);

    @Named("userIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toUserId(UserDTO user);

    @Override
    default void partialUpdate(SignatureInformation entity, SignatureInformationDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "user", source = "user", qualifiedByName = "userIdEntity")
    void customPartialUpdate(@MappingTarget SignatureInformation entity, SignatureInformationDTO dto);
}
