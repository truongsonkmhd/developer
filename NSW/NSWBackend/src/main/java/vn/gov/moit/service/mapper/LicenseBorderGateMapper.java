package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.License;
import vn.gov.moit.domain.LicenseBorderGate;
import vn.gov.moit.service.dto.LicenseBorderGateDTO;
import vn.gov.moit.service.dto.LicenseDTO;

/**
 * Mapper for the entity {@link LicenseBorderGate} and its DTO {@link LicenseBorderGateDTO}.
 */
@Mapper(componentModel = "spring")
public interface LicenseBorderGateMapper extends EntityMapper<LicenseBorderGateDTO, LicenseBorderGate> {
    @Mapping(target = "licenses", source = "licenses", qualifiedByName = "licenseId")
    LicenseBorderGateDTO toDto(LicenseBorderGate s);

    @Named("licenseId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    LicenseDTO toDtoLicenseId(License license);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }


    // DuowngTora \\
    @Mapping(target = "licenses", source = "licenses", qualifiedByName = "licenseIdEntity")
    LicenseBorderGate toEntity(LicenseBorderGateDTO licenseBorderGateDTO);

    @Named("licenseIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    License toLicenseId(LicenseDTO licenseDTO);

    @Override
    default void partialUpdate(LicenseBorderGate entity, LicenseBorderGateDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "licenses", source = "licenses", qualifiedByName = "licenseIdEntity")
    void customPartialUpdate(@MappingTarget LicenseBorderGate entity, LicenseBorderGateDTO dto);

}
