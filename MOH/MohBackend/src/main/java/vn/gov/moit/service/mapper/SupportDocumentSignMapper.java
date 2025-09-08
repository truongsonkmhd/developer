package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.SupportDocument;
import vn.gov.moit.domain.SupportDocumentSign;
import vn.gov.moit.domain.User;
import vn.gov.moit.service.dto.SupportDocumentDTO;
import vn.gov.moit.service.dto.SupportDocumentSignDTO;
import vn.gov.moit.service.dto.UserDTO;

/**
 * Mapper for the entity {@link SupportDocumentSign} and its DTO {@link SupportDocumentSignDTO}.
 */
@Mapper(componentModel = "spring")
public interface SupportDocumentSignMapper extends EntityMapper<SupportDocumentSignDTO, SupportDocumentSign> {
    @Mapping(target = "supportDocument", source = "supportDocument", qualifiedByName = "supportDocumentId")
    @Mapping(target = "user", source = "user", qualifiedByName = "userId")
    SupportDocumentSignDTO toDto(SupportDocumentSign s);

    @Named("supportDocumentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    SupportDocumentDTO toDtoSupportDocumentId(SupportDocument supportDocument);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }


    @Mapping(target = "supportDocument", source = "supportDocument", qualifiedByName = "supportDocumentEntityId")
    @Mapping(target = "user", source = "user", qualifiedByName = "userEntityId")
    SupportDocumentSign toEntity(SupportDocumentSignDTO dto);

    @Named("supportDocumentEntityId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    SupportDocument toEntitySupportDocumentId(SupportDocumentDTO dto);

    @Named("userEntityId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toEntityUserId(UserDTO dto);

    // DuowngTora \\

    @Override
    default void partialUpdate(SupportDocumentSign entity, SupportDocumentSignDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "supportDocument", source = "supportDocument", qualifiedByName = "supportDocumentEntityId")
    @Mapping(target = "user", source = "user", qualifiedByName = "userEntityId")
    void customPartialUpdate(@MappingTarget SupportDocumentSign entity, SupportDocumentSignDTO dto);

}
