package vn.gov.moit.service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import vn.gov.moit.domain.EditLicenseProcessHistory;
import vn.gov.moit.domain.RetrieveLicenseProcessHistory;
import vn.gov.moit.service.dto.EditLicenseProcessHistoryDTO;
import vn.gov.moit.service.dto.RetrieveLicenseProcessHistoryDTO;

@Mapper(componentModel = "spring")
public interface RetrieveLicenseProcessHistoryMapper {

    RetrieveLicenseProcessHistoryMapper INSTANCE = Mappers.getMapper(RetrieveLicenseProcessHistoryMapper.class);

    @Mapping(source = "processor.fullName", target = "userName")
    RetrieveLicenseProcessHistoryDTO toDto(RetrieveLicenseProcessHistory entity);

}

