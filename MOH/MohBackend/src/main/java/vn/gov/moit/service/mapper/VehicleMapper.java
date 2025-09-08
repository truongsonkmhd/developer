package vn.gov.moit.service.mapper;

import org.mapstruct.*;
import vn.gov.moit.domain.Vehicle;
import vn.gov.moit.service.dto.VehicleDTO;

/**
 * Mapper for the entity {@link Vehicle} and its DTO {@link VehicleDTO}.
 */
@Mapper(componentModel = "spring")
public interface VehicleMapper extends EntityMapper<VehicleDTO, Vehicle> {}
