package vn.gov.moit.service.mapper;

import org.mapstruct.*;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.documentDetail.Document04;
import vn.gov.moit.service.dto.Document04Dto;
import vn.gov.moit.service.dto.DocumentDTO;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface Document04Mapper extends EntityMapper<Document04Dto, Document04> {
    @Mapping(target = "document", source = "document", qualifiedByName = "documentId")
    Document04Dto toDto(Document04 entity);

    @Named("documentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentDTO toDtoDocument(Document entity);

    @Mapping(target = "document", source = "document", qualifiedByName = "documentEntityId")
    Document04 toEntity(Document04Dto dto);

    @Named("documentEntityId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Document toEntityDocument(DocumentDTO dto);

    // duowngtora \\
    @Override
    default void partialUpdate(Document04 entity, Document04Dto dto) {
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "documentEntityId")
    void customPartialUpdate(@MappingTarget Document04 entity, Document04Dto dto);
}
