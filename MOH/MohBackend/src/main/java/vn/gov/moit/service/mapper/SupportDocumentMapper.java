package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.SupportDocument;
import vn.gov.moit.domain.User;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.SupportDocumentDTO;
import vn.gov.moit.service.dto.UserDTO;

/**
 * Mapper for the entity {@link SupportDocument} and its DTO {@link SupportDocumentDTO}.
 */
@Mapper(componentModel = "spring")
public interface SupportDocumentMapper extends EntityMapper<SupportDocumentDTO, SupportDocument> {
    @Mapping(target = "document", source = "document", qualifiedByName = "documentId")
    @Mapping(target = "created", source = "created", qualifiedByName = "userId")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userId")
    SupportDocumentDTO toDto(SupportDocument s);

    @Named("documentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentDTO toDtoDocumentId(Document document);

    @Named("userId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    UserDTO toDtoUserId(User user);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }

    @Mapping(target = "document", source = "document", qualifiedByName = "documentEntityId")
    @Mapping(target = "created", source = "created", qualifiedByName = "userEntityId")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userEntityId")
    SupportDocument toEntity(SupportDocumentDTO dto);

    @Named("documentEntityId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Document toEntityDocumentId(DocumentDTO dto);

    @Named("userEntityId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toEntityUserId(UserDTO userDto);

    // DuowngTora \\

    @Override
    default void partialUpdate(SupportDocument entity, SupportDocumentDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "documentEntityId")
    @Mapping(target = "created", source = "created", qualifiedByName = "userEntityId")
    @Mapping(target = "modified", source = "modified", qualifiedByName = "userEntityId")
    void customPartialUpdate(@MappingTarget SupportDocument entity, SupportDocumentDTO dto);
}
