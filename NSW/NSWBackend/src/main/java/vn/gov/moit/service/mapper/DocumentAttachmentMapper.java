package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.DocumentAttachment;
import vn.gov.moit.domain.DocumentAttachmentType;
import vn.gov.moit.service.dto.DocumentAttachmentDTO;
import vn.gov.moit.service.dto.DocumentAttachmentTypeDTO;
import vn.gov.moit.service.dto.DocumentDTO;

/**
 * Mapper for the entity {@link DocumentAttachment} and its DTO {@link DocumentAttachmentDTO}.
 */
@Mapper(componentModel = "spring")
public interface DocumentAttachmentMapper extends EntityMapper<DocumentAttachmentDTO, DocumentAttachment> {
    @Mapping(target = "document", source = "document", qualifiedByName = "documentId")
    @Mapping(target = "docAttachmentType", source = "docAttachmentType", qualifiedByName = "documentAttachmentTypeId")
    DocumentAttachmentDTO toDto(DocumentAttachment s);

    @Named("documentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentDTO toDtoDocumentId(Document document);

    @Named("documentAttachmentTypeId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentAttachmentTypeDTO toDtoDocumentAttachmentTypeId(DocumentAttachmentType documentAttachmentType);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }


    // DuowngTora \\

    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    @Mapping(target = "docAttachmentType", source = "docAttachmentType", qualifiedByName = "documentAttachmentTypeIdEntity")
    DocumentAttachment toEntity(DocumentAttachmentDTO documentAttachmentDTO);

    @Named("documentIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Document toDocumentId(DocumentDTO document);

    @Named("documentAttachmentTypeIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentAttachmentType toDocumentAttachmentTypeId(DocumentAttachmentTypeDTO documentAttachmentTypeDto);


//    @Override
//    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
//    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
//    @Mapping(target = "docAttachmentType", source = "docAttachmentType", qualifiedByName = "documentAttachmentTypeIdEntity")
    default void partialUpdate(DocumentAttachment entity, DocumentAttachmentDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    @Mapping(target = "docAttachmentType", source = "docAttachmentType", qualifiedByName = "documentAttachmentTypeIdEntity")
    void customPartialUpdate(@MappingTarget DocumentAttachment entity, DocumentAttachmentDTO dto);
}
