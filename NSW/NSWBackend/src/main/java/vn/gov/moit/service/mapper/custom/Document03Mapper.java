package vn.gov.moit.service.mapper.custom;

import org.mapstruct.*;
import vn.gov.moit.domain.Document03;
import vn.gov.moit.service.dto.custom.Document03Dto;
import vn.gov.moit.service.mapper.EntityMapper;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface Document03Mapper extends EntityMapper<Document03Dto, Document03> {
    @Override
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Document03 toEntity(Document03Dto dto);

    @Override
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Document03Dto toDto(Document03 e);

    @Override
    default void partialUpdate(Document03 entity, Document03Dto dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void customPartialUpdate(@MappingTarget Document03 e, Document03Dto dto);
}
