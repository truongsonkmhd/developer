package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.User;
import vn.gov.moit.domain.UserInDocument;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.UserDTO;
import vn.gov.moit.service.dto.UserInDocumentDTO;

/**
 * Mapper for the entity {@link UserInDocument} and its DTO {@link UserInDocumentDTO}.
 */
@Mapper(componentModel = "spring")
public interface UserInDocumentMapper extends EntityMapper<UserInDocumentDTO, UserInDocument> {
    @Mapping(target = "document", source = "document", qualifiedByName = "documentId")
    @Mapping(target = "user", source = "user", qualifiedByName = "userId")
    UserInDocumentDTO toDto(UserInDocument s);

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

    // DuowngTora \\
    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    @Mapping(target = "user", source = "user", qualifiedByName = "userIdEntity")
    UserInDocument toEntity(UserInDocumentDTO userInDocumentDTO);

    @Named("documentIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Document toDocumentId(DocumentDTO documentDTO);

    @Named("userIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toUserId(UserDTO userDTO);

//    @Override
//    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
//    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
//    @Mapping(target = "user", source = "user", qualifiedByName = "userIdEntity")
    default void partialUpdate(UserInDocument entity, UserInDocumentDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    @Mapping(target = "user", source = "user", qualifiedByName = "userIdEntity")
    void customPartialUpdate(@MappingTarget UserInDocument entity, UserInDocumentDTO dto);
}
