package vn.gov.moit.service.mapper.custom;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import vn.gov.moit.domain.FileStorage;
import vn.gov.moit.service.dto.custom.FileStorageDto;
import vn.gov.moit.service.mapper.EntityMapper;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface FileStorageMapper extends EntityMapper<FileStorageDto, FileStorage> {

}
