package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.DocumentHistory;
import vn.gov.moit.domain.User;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.DocumentHistoryDTO;
import vn.gov.moit.service.dto.UserDTO;

/**
 * Mapper for the entity {@link DocumentHistory} and its DTO {@link DocumentHistoryDTO}.
 */
@Mapper(componentModel = "spring")
public interface DocumentHistoryMapper extends EntityMapper<DocumentHistoryDTO, DocumentHistory> {
    @Mapping(target = "document", source = "document", qualifiedByName = "documentId")
    @Mapping(target = "processor", source = "processor", qualifiedByName = "userId")
    DocumentHistoryDTO toDto(DocumentHistory s);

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
    @Mapping(target = "processor", source = "processor", qualifiedByName = "userIdEntity")
    DocumentHistory toEntity(DocumentHistoryDTO documentHistoryDTO);


    @Named("documentIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Document toDtoDocumentId(DocumentDTO document);

    @Named("userIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    User toDtoUserId(UserDTO user);

//    @Override
//    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
//    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
//    @Mapping(target = "processor", source = "processor", qualifiedByName = "userIdEntity")
    default void partialUpdate(DocumentHistory entity, DocumentHistoryDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    @Mapping(target = "processor", source = "processor", qualifiedByName = "userIdEntity")
    void customPartialUpdate(@MappingTarget DocumentHistory entity, DocumentHistoryDTO dto);
}
