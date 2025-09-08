package vn.gov.moit.service.mapper;

import org.mapstruct.*;
import vn.gov.moit.domain.DocumentAttachmentType;
import vn.gov.moit.service.dto.DocumentAttachmentTypeDTO;

/**
 * Mapper for the entity {@link DocumentAttachmentType} and its DTO {@link DocumentAttachmentTypeDTO}.
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface DocumentAttachmentTypeMapper extends EntityMapper<DocumentAttachmentTypeDTO, DocumentAttachmentType> {}
