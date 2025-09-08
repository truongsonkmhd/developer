package vn.gov.moit.service.mapper;

import java.util.Set;
import org.mapstruct.*;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.DocumentAttachment;
import vn.gov.moit.domain.documentDetail.Document01;
import vn.gov.moit.service.dto.Document01Dto;
import vn.gov.moit.service.dto.DocumentAttachmentDTO;
import vn.gov.moit.service.dto.DocumentDTO;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface Document01Mapper extends EntityMapper<Document01Dto, Document01> {
    @Override
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "documentEntity")
    Document01 toEntity(Document01Dto document01Dto);

    @Named("documentEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "companyName", source = "companyName")
    @Mapping(target = "companyCode", source = "companyCode")
    @Mapping(target = "companyFax", source = "companyFax")
    @Mapping(target = "nswCode", source = "nswCode")
    @Mapping(target = "address", source = "address")
    @Mapping(target = "docAttachmentLists", source = "docAttachmentLists", qualifiedByName = "documentAttachmentEntity")
    Document toEntity(DocumentDTO dto);

    @Named("documentAttachmentEntity")
    @IterableMapping(qualifiedByName = "singleDocumentAttachmentEntity")
    Set<DocumentAttachment> toEntity(Set<DocumentAttachmentDTO> dtos);

    @Named("singleDocumentAttachmentEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "fileName", source = "fileName")
    @Mapping(target = "extension", source = "extension")
    @Mapping(target = "idInFileServer", source = "idInFileServer")
    DocumentAttachment toEntity(DocumentAttachmentDTO dto);

    @Override
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "documentDto")
    Document01Dto toDto(Document01 document01);

    @Named("documentDto")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "companyName", source = "companyName")
    @Mapping(target = "companyCode", source = "companyCode")
    @Mapping(target = "companyFax", source = "companyFax")
    @Mapping(target = "address", source = "address")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "nswCode", source = "nswCode")
    @Mapping(target = "tenThuTuc", source = "tenThuTuc")
    @Mapping(target = "loaiThuTuc", source = "loaiThuTuc")
    @Mapping(target = "receiveTime", source = "receiveTime")
    @Mapping(target = "processDeadlineTime", source = "processDeadlineTime")
    @Mapping(target = "docAttachmentLists", source = "docAttachmentLists", qualifiedByName = "documentAttachmentDto")
    DocumentDTO toDto(Document entity);

    @Named("documentAttachmentDto")
    @IterableMapping(qualifiedByName = "singleDocumentAttachmentDto")
    Set<DocumentAttachmentDTO> toDto(Set<DocumentAttachment> entity);

    @Named("singleDocumentAttachmentDto")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "fileName", source = "fileName")
    @Mapping(target = "extension", source = "extension")
    @Mapping(target = "link", source = "link")
    @Mapping(target = "idInFileServer", source = "idInFileServer")
    DocumentAttachmentDTO toDto(DocumentAttachment entity);

    @Override
    default void partialUpdate(Document01 entity, Document01Dto dto) {
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "documentEntity")
    void customPartialUpdate(@MappingTarget Document01 entity, Document01Dto dto);
}
