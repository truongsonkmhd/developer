package vn.gov.moit.service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;
import vn.gov.moit.domain.RequestEditLicense;
import vn.gov.moit.service.dto.RequestEditLicenseDTO;

@Mapper(componentModel = "spring")
public interface RequestEditLicenseMapper {

    RequestEditLicenseMapper INSTANCE = Mappers.getMapper(RequestEditLicenseMapper.class);

    @Mappings({
        @Mapping(source = "requestUser.userName", target = "requestUserName"),
        @Mapping(source = "approveUser.userName", target = "approveUserName"),
        @Mapping(source = "docDataEdit", target = "docDataEdit"),
        @Mapping(source = "docData", target = "docData")
    })
    RequestEditLicenseDTO toDto(RequestEditLicense entity);

}

