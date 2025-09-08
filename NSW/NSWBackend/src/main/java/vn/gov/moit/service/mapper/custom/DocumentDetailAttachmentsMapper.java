package vn.gov.moit.service.mapper.custom;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import vn.gov.moit.domain.DocumentDetailAttachments;
import vn.gov.moit.service.dto.custom.DocumentDetailAttachmentsDto;
import vn.gov.moit.service.mapper.EntityMapper;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface DocumentDetailAttachmentsMapper extends EntityMapper<DocumentDetailAttachmentsDto, DocumentDetailAttachments> {
}
