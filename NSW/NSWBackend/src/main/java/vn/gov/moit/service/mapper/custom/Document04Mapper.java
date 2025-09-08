package vn.gov.moit.service.mapper.custom;

import org.mapstruct.*;
import vn.gov.moit.domain.Document04;
import vn.gov.moit.service.dto.custom.Document04Dto;
import vn.gov.moit.service.mapper.EntityMapper;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface Document04Mapper extends EntityMapper<Document04Dto, Document04> {
    @Override
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Document04 toEntity(Document04Dto document04Dto);

    @Override
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Document04Dto toDto(Document04 document04);

    @Override
    default void partialUpdate(Document04 entity, Document04Dto dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void customPartialUpdate(@MappingTarget Document04 document04, Document04Dto document04Dto);
}
