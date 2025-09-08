package vn.gov.moit.service.mapper;

import java.util.Objects;
import java.util.UUID;
import org.mapstruct.*;
import vn.gov.moit.domain.CompanyInfo;
import vn.gov.moit.domain.District;
import vn.gov.moit.domain.Province;
import vn.gov.moit.domain.Ward;
import vn.gov.moit.service.dto.CompanyInfoDTO;
import vn.gov.moit.service.dto.DistrictDTO;
import vn.gov.moit.service.dto.ProvinceDTO;
import vn.gov.moit.service.dto.WardDTO;

/**
 * Mapper for the entity {@link CompanyInfo} and its DTO {@link CompanyInfoDTO}.
 */
@Mapper(componentModel = "spring")
public interface CompanyInfoMapper extends EntityMapper<CompanyInfoDTO, CompanyInfo> {
    @Mapping(target = "province", source = "province", qualifiedByName = "provinceId")
    @Mapping(target = "district", source = "district", qualifiedByName = "districtId")
    @Mapping(target = "ward", source = "ward", qualifiedByName = "wardId")
    CompanyInfoDTO toDto(CompanyInfo s);

    @Named("provinceId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ProvinceDTO toDtoProvinceId(Province province);

    @Named("districtId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DistrictDTO toDtoDistrictId(District district);

    @Named("wardId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    WardDTO toDtoWardId(Ward ward);

    default String map(UUID value) {
        return Objects.toString(value, null);
    }
}
