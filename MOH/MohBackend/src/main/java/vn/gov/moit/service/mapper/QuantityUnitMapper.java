package vn.gov.moit.service.mapper;

import org.mapstruct.*;
import vn.gov.moit.domain.QuantityUnit;
import vn.gov.moit.service.dto.QuantityUnitDTO;

/**
 * Mapper for the entity {@link QuantityUnit} and its DTO {@link QuantityUnitDTO}.
 */
@Mapper(componentModel = "spring")
public interface QuantityUnitMapper extends EntityMapper<QuantityUnitDTO, QuantityUnit> {}
