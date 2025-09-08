package vn.gov.moit.service.mapper;

import org.mapstruct.*;
import vn.gov.moit.domain.DocumentAttachmentType;
import vn.gov.moit.service.dto.DocumentAttachmentTypeDTO;

/**
 * Mapper for the entity {@link DocumentAttachmentType} and its DTO {@link DocumentAttachmentTypeDTO}.
 */
@Mapper(componentModel = "spring")
public interface DocumentAttachmentTypeMapper extends EntityMapper<DocumentAttachmentTypeDTO, DocumentAttachmentType> {}
