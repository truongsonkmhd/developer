package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.DocumentBorderGate;
import vn.gov.moit.service.dto.DocumentBorderGateDTO;
import vn.gov.moit.service.dto.DocumentDTO;

/**
 * Mapper for the entity {@link DocumentBorderGate} and its DTO {@link DocumentBorderGateDTO}.
 */
@Mapper(componentModel = "spring")
public interface DocumentBorderGateMapper extends EntityMapper<DocumentBorderGateDTO, DocumentBorderGate> {
    @Mapping(target = "document", source = "document", qualifiedByName = "documentId")
    DocumentBorderGateDTO toDto(DocumentBorderGate s);

    @Named("documentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentDTO toDtoDocumentId(Document document);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }

    // DuowngTora \\
    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    DocumentBorderGate toEntity(DocumentBorderGateDTO documentBorderGateDTO);

    @Named("documentIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Document toDocumentId(DocumentDTO documentDTO);

//    @Override
//    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
//    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    default void partialUpdate(DocumentBorderGate entity, DocumentBorderGateDTO dto){
        this.partialUpdateCustom(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "documentIdEntity")
    void partialUpdateCustom(@MappingTarget DocumentBorderGate entity, DocumentBorderGateDTO dto);
}
