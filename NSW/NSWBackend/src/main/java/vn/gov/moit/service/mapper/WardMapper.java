package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.District;
import vn.gov.moit.domain.Province;
import vn.gov.moit.domain.Ward;
import vn.gov.moit.service.dto.DistrictDTO;
import vn.gov.moit.service.dto.ProvinceDTO;
import vn.gov.moit.service.dto.WardDTO;

/**
 * Mapper for the entity {@link Ward} and its DTO {@link WardDTO}.
 */
@Mapper(componentModel = "spring")
public interface WardMapper extends EntityMapper<WardDTO, Ward> {
//    @Mapping(target = "district", source = "district", qualifiedByName = "districtId")
//    WardDTO toDto(Ward s);

//    @Named("districtId")
//    @BeanMapping(ignoreByDefault = true)
//    @Mapping(target = "id", source = "id")
////    @Mapping(target = "name", source = "name")
////    @Mapping(target = "province", source = "province", qualifiedByName = "provinceId")
//    DistrictDTO toDtoDistrictId(District district);

    @Override
    @Mapping(target = "province", ignore = true)
    WardDTO toDto(Ward s);

    @Named("provinceId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "name", source = "name")
    ProvinceDTO toDtoProvinceId(Province province);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }
}
