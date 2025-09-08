package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.License;
import vn.gov.moit.domain.LicenseDrugPrecursor;
import vn.gov.moit.domain.OriginCountry;
import vn.gov.moit.domain.QuantityUnit;
import vn.gov.moit.service.dto.LicenseDTO;
import vn.gov.moit.service.dto.LicenseDrugPrecursorDTO;
import vn.gov.moit.service.dto.OriginCountryDTO;
import vn.gov.moit.service.dto.QuantityUnitDTO;

/**
 * Mapper for the entity {@link LicenseDrugPrecursor} and its DTO {@link LicenseDrugPrecursorDTO}.
 */
@Mapper(componentModel = "spring")
public interface LicenseDrugPrecursorMapper extends EntityMapper<LicenseDrugPrecursorDTO, LicenseDrugPrecursor> {
    @Mapping(target = "license", source = "license", qualifiedByName = "licenseId")
    @Mapping(target = "quantityUnit", source = "quantityUnit", qualifiedByName = "quantityUnitId")
    @Mapping(target = "originCountry", source = "originCountry", qualifiedByName = "originCountryId")
    LicenseDrugPrecursorDTO toDto(LicenseDrugPrecursor s);

    @Named("licenseId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    LicenseDTO toDtoLicenseId(License license);

    @Named("quantityUnitId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    QuantityUnitDTO toDtoQuantityUnitId(QuantityUnit quantityUnit);

    @Named("originCountryId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OriginCountryDTO toDtoOriginCountryId(OriginCountry originCountry);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }

    // DuowngTora \\
    @Mapping(target = "license", source = "license", qualifiedByName = "licenseIdEntity")
    @Mapping(target = "quantityUnit", source = "quantityUnit", qualifiedByName = "quantityUnitIdEntity")
    @Mapping(target = "originCountry", source = "originCountry", qualifiedByName = "originCountryIdEntity")
    LicenseDrugPrecursor toEntity(LicenseDrugPrecursorDTO licenseDrugPrecursorDTO);

    @Named("licenseIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    License toLicenseId(LicenseDTO licenseDTO);

    @Named("quantityUnitIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    QuantityUnit toQuantityUnitId(QuantityUnitDTO quantityUnitDTO);

    @Named("originCountryIdEntity")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    OriginCountry toOriginCountryId(OriginCountryDTO originCountryDTO);


    @Override
    default void partialUpdate(LicenseDrugPrecursor entity, LicenseDrugPrecursorDTO dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "license", source = "license", qualifiedByName = "licenseIdEntity")
    @Mapping(target = "quantityUnit", source = "quantityUnit", qualifiedByName = "quantityUnitIdEntity")
    @Mapping(target = "originCountry", source = "originCountry", qualifiedByName = "originCountryIdEntity")
    void customPartialUpdate(@MappingTarget LicenseDrugPrecursor entity, LicenseDrugPrecursorDTO dto);
}
