package vn.gov.moit.service.mapper;

import org.mapstruct.*;
import vn.gov.moit.domain.ConfigBindingTemplate;
import vn.gov.moit.service.dto.ConfigBindingTemplateDTO;

/**
 * Mapper for the entity {@link ConfigBindingTemplate} and its DTO {@link ConfigBindingTemplateDTO}.
 */
@Mapper(componentModel = "spring")
public interface ConfigBindingTemplateMapper extends EntityMapper<ConfigBindingTemplateDTO, ConfigBindingTemplate> {}
