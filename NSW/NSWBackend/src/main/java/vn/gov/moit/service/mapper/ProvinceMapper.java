package vn.gov.moit.service.mapper;

import org.mapstruct.*;
import vn.gov.moit.domain.Province;
import vn.gov.moit.service.dto.ProvinceDTO;

/**
 * Mapper for the entity {@link Province} and its DTO {@link ProvinceDTO}.
 */
@Mapper(componentModel = "spring")
public interface ProvinceMapper extends EntityMapper<ProvinceDTO, Province> {}
