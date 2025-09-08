package vn.gov.moit.service.mapper;

import org.mapstruct.*;
import vn.gov.moit.domain.BorderGate;
import vn.gov.moit.service.dto.BorderGateDTO;

/**
 * Mapper for the entity {@link BorderGate} and its DTO {@link BorderGateDTO}.
 */
@Mapper(componentModel = "spring")
public interface BorderGateMapper extends EntityMapper<BorderGateDTO, BorderGate> {}
