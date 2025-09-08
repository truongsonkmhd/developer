package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.DocumentCustomFormality;
import vn.gov.moit.service.dto.DocumentCustomFormalityDTO;
import vn.gov.moit.service.dto.DocumentDTO;

/**
 * Mapper for the entity {@link DocumentCustomFormality} and its DTO {@link DocumentCustomFormalityDTO}.
 */
@Mapper(componentModel = "spring")
public interface DocumentCustomFormalityMapper extends EntityMapper<DocumentCustomFormalityDTO, DocumentCustomFormality> {
    @Mapping(target = "document", source = "document", qualifiedByName = "documentId")
    DocumentCustomFormalityDTO toDto(DocumentCustomFormality s);

    @Named("documentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentDTO toDtoDocumentId(Document document);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }

    // DuowngTora \\
    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    DocumentCustomFormality toEntity(DocumentCustomFormalityDTO documentCustomFormalityDTO);

    @Named("documentIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Document toDocumentId(DocumentDTO documentDTO);

//    @Override
//    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
//    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    default void partialUpdate(DocumentCustomFormality entity, DocumentCustomFormalityDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    void customPartialUpdate(@MappingTarget DocumentCustomFormality entity, DocumentCustomFormalityDTO dto);
}
