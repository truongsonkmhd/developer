package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.DocumentAttachmentHistory;
import vn.gov.moit.domain.DocumentHistory;
import vn.gov.moit.service.dto.DocumentAttachmentHistoryDTO;
import vn.gov.moit.service.dto.DocumentHistoryDTO;

/**
 * Mapper for the entity {@link DocumentAttachmentHistory} and its DTO {@link DocumentAttachmentHistoryDTO}.
 */
@Mapper(componentModel = "spring")
public interface DocumentAttachmentHistoryMapper extends EntityMapper<DocumentAttachmentHistoryDTO, DocumentAttachmentHistory> {
    @Mapping(target = "documentHistory", source = "documentHistory", qualifiedByName = "documentHistoryId")
    DocumentAttachmentHistoryDTO toDto(DocumentAttachmentHistory s);

    @Named("documentHistoryId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentHistoryDTO toDtoDocumentHistoryId(DocumentHistory documentHistory);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }

    // DuowngTora \\

    @Mapping(target = "documentHistory", source = "documentHistory", qualifiedByName = "documentHistoryIdEntity")
    DocumentAttachmentHistory toEntity(DocumentAttachmentHistoryDTO documentAttachmentHistoryDTO);

    @Named("documentHistoryIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentHistory toDocumentHistoryId(DocumentHistoryDTO documentHistoryDTO);

    default void partialUpdate(DocumentAttachmentHistory entity, DocumentAttachmentHistoryDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "documentHistory", source = "documentHistory", qualifiedByName = "documentHistoryIdEntity")
    void customPartialUpdate(@MappingTarget DocumentAttachmentHistory entity, DocumentAttachmentHistoryDTO dto);
}
