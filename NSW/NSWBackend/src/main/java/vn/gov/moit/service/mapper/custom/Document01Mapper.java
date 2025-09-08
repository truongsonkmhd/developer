package vn.gov.moit.service.mapper.custom;

import org.mapstruct.*;
import vn.gov.moit.domain.Document01;
import vn.gov.moit.service.dto.custom.Document01Dto;
import vn.gov.moit.service.mapper.EntityMapper;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface Document01Mapper extends EntityMapper<Document01Dto, Document01> {
    @Override
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Document01 toEntity(Document01Dto document01Dto);

    @Override
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Document01Dto toDto(Document01 document01);

    @Override
    default void partialUpdate(Document01 entity, Document01Dto dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void customPartialUpdate(@MappingTarget Document01 entity, Document01Dto dto);
}
