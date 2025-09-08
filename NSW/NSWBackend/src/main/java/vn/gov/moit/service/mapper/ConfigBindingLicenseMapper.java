package vn.gov.moit.service.mapper;

import org.mapstruct.*;
import vn.gov.moit.domain.ConfigBindingLicense;
import vn.gov.moit.service.dto.ConfigBindingLicenseDTO;

/**
 * Mapper for the entity {@link ConfigBindingLicense} and its DTO {@link ConfigBindingLicenseDTO}.
 */
@Mapper(componentModel = "spring")
public interface ConfigBindingLicenseMapper extends EntityMapper<ConfigBindingLicenseDTO, ConfigBindingLicense> {}
