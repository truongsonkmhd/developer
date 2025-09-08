package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.User;
import vn.gov.moit.domain.UserDocumentShared;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.UserDTO;
import vn.gov.moit.service.dto.UserDocumentSharedDTO;

/**
 * Mapper for the entity {@link UserDocumentShared} and its DTO {@link UserDocumentSharedDTO}.
 */
@Mapper(componentModel = "spring")
public interface UserDocumentSharedMapper extends EntityMapper<UserDocumentSharedDTO, UserDocumentShared> {
    @Mapping(target = "document", source = "document", qualifiedByName = "documentId")
    @Mapping(target = "user", source = "user", qualifiedByName = "userId")
    UserDocumentSharedDTO toDto(UserDocumentShared s);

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

    // Duowngtora \\

    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    @Mapping(target = "user", source = "user", qualifiedByName = "userIdEntity")
    UserDocumentShared toEntity(UserDocumentSharedDTO dto);

    @Named("documentIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Document toEntityDocumentId(DocumentDTO document);

    @Named("userIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toEntityUserId(UserDTO user);

    default void partialUpdate(UserDocumentShared entity, UserDocumentSharedDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    @Mapping(target = "user", source = "user", qualifiedByName = "userIdEntity")
    void customPartialUpdate(@MappingTarget UserDocumentShared entity, UserDocumentSharedDTO dto);
}
