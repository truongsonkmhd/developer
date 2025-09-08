package vn.gov.moit.service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import vn.gov.moit.domain.EditLicenseProcessHistory;
import vn.gov.moit.service.dto.EditLicenseProcessHistoryDTO;

@Mapper(componentModel = "spring")
public interface EditLicenseProcessHistoryMapper {

    EditLicenseProcessHistoryMapper INSTANCE = Mappers.getMapper(EditLicenseProcessHistoryMapper.class);

    @Mapping(source = "processor.fullName", target = "userName")
    EditLicenseProcessHistoryDTO toDto(EditLicenseProcessHistory entity);

}

