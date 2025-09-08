package vn.gov.moit.service.mapper;

import org.mapstruct.*;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.DocumentResult;
import vn.gov.moit.domain.DocumentSupplementReq;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.DocumentResultDto;
import vn.gov.moit.service.dto.DocumentSupplementReqDto;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface DocumentSupplementReqMapper extends EntityMapper<DocumentSupplementReqDto, DocumentSupplementReq> {

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "toDocumentDtoId")
    DocumentSupplementReqDto toDto(DocumentSupplementReq documentResult);

    @Named("toDocumentDtoId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentDTO toDto(Document document);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "toDocumentEntityId")
    DocumentSupplementReq toEntity(DocumentSupplementReqDto documentSupplementReqDto);

    @Named("toDocumentEntityId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Document toEntity(DocumentDTO documentDTO);

    @Override
    default void partialUpdate(DocumentSupplementReq entity, DocumentSupplementReqDto dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "toDocumentEntityId")
    void customPartialUpdate(@MappingTarget DocumentSupplementReq entity, DocumentSupplementReqDto dto);


}
