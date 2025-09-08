package vn.gov.moit.service.mapper;

import org.mapstruct.*;
import vn.gov.moit.service.dto.DocumentResultDto;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.DocumentResult;
import vn.gov.moit.service.dto.DocumentDTO;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface DocumentResultMapper extends EntityMapper<DocumentResultDto, DocumentResult> {

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "toDocumentDtoId")
    DocumentResultDto toDto(DocumentResult documentResult);

    @Named("toDocumentDtoId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentDTO toDto(Document document);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "toDocumentEntityId")
    DocumentResult toEntity(DocumentResultDto documentResultDto);

    @Named("toDocumentEntityId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Document toEntity(DocumentDTO documentDTO);

    @Override
    default void partialUpdate(DocumentResult entity, DocumentResultDto dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "toDocumentEntityId")
    void customPartialUpdate(@MappingTarget DocumentResult entity, DocumentResultDto dto);


}
