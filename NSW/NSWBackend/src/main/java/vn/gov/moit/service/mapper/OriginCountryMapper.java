package vn.gov.moit.service.mapper;

import org.mapstruct.*;
import vn.gov.moit.domain.OriginCountry;
import vn.gov.moit.service.dto.OriginCountryDTO;

/**
 * Mapper for the entity {@link OriginCountry} and its DTO {@link OriginCountryDTO}.
 */
@Mapper(componentModel = "spring")
public interface OriginCountryMapper extends EntityMapper<OriginCountryDTO, OriginCountry> {}
