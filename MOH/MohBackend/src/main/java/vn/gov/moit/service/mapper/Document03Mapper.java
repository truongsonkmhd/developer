package vn.gov.moit.service.mapper;

import org.mapstruct.*;
import vn.gov.moit.Document03Dto;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.documentDetail.Document03;
import vn.gov.moit.service.dto.DocumentDTO;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface Document03Mapper extends EntityMapper<Document03Dto, Document03>{

    @Mapping(target = "document", source = "document", qualifiedByName = "documentId")
    Document03Dto toDto(Document03 entity);

    @Named("documentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentDTO toDocument(Document entity);

    @Mapping(target = "document", source = "document", qualifiedByName = "documentEntityId")
    Document03 toEntity(Document03Dto dto);

    @Named("documentEntityId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Document toEntityDocument(DocumentDTO dto);

    @Override
    default void partialUpdate(Document03 entity, Document03Dto dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "documentEntityId")
    void customPartialUpdate(@MappingTarget Document03 entity, Document03Dto dto);

}
