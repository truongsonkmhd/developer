package vn.gov.moit.service.mapper;

import org.mapstruct.*;
import vn.gov.moit.domain.CustomFormality;
import vn.gov.moit.service.dto.CustomFormalityDTO;

/**
 * Mapper for the entity {@link CustomFormality} and its DTO {@link CustomFormalityDTO}.
 */
@Mapper(componentModel = "spring")
public interface CustomFormalityMapper extends EntityMapper<CustomFormalityDTO, CustomFormality> {}
