package vn.gov.moit.service.mapper;

import org.mapstruct.*;
import vn.gov.moit.domain.LicenseNumberYear;
import vn.gov.moit.service.dto.LicenseNumberYearDTO;

/**
 * Mapper for the entity {@link LicenseNumberYear} and its DTO {@link LicenseNumberYearDTO}.
 */
@Mapper(componentModel = "spring")
public interface LicenseNumberYearMapper extends EntityMapper<LicenseNumberYearDTO, LicenseNumberYear> {}
