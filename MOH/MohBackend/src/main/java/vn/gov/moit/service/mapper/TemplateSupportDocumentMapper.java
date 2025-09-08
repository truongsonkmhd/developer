package vn.gov.moit.service.mapper;

import org.mapstruct.*;
import vn.gov.moit.domain.TemplateSupportDocument;
import vn.gov.moit.service.dto.TemplateSupportDocumentDTO;

/**
 * Mapper for the entity {@link TemplateSupportDocument} and its DTO {@link TemplateSupportDocumentDTO}.
 */
@Mapper(componentModel = "spring")
public interface TemplateSupportDocumentMapper extends EntityMapper<TemplateSupportDocumentDTO, TemplateSupportDocument> {}
