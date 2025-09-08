package vn.gov.moit.service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;
import vn.gov.moit.domain.RequestEditLicense;
import vn.gov.moit.domain.RequestRetrieveLicense;
import vn.gov.moit.service.dto.RequestEditLicenseDTO;
import vn.gov.moit.service.dto.RequestRetrieveLicenseDTO;

@Mapper(componentModel = "spring")
public interface RequestRetrieveLicenseMapper {

    RequestRetrieveLicenseMapper INSTANCE = Mappers.getMapper(RequestRetrieveLicenseMapper.class);

    @Mappings({
        @Mapping(source = "requestUser.userName", target = "requestUserName"),
        @Mapping(source = "approveUser.userName", target = "approveUserName")
    })
    RequestRetrieveLicenseDTO toDto(RequestRetrieveLicense entity);

}

