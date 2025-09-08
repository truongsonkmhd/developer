package vn.gov.moit.service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import vn.gov.moit.domain.EditPendingLicense;
import vn.gov.moit.service.dto.EditPendingLicenseDTO;

@Mapper(componentModel = "spring")
public interface EditPendingLicenseMapper {

    EditPendingLicenseMapper INSTANCE = Mappers.getMapper(EditPendingLicenseMapper.class);

    @Mapping(source = "processor.userName", target = "userName")
    @Mapping(source = "processor.fullName", target = "fullName")
    EditPendingLicenseDTO toDto(EditPendingLicense entity);

    @Mapping(target = "processor.userName", source = "userName")
    @Mapping(target = "processor.fullName", source = "fullName")
    EditPendingLicense toEntity(EditPendingLicenseDTO dto);
}
