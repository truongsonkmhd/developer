package vn.gov.moit.service.mapper;

import org.mapstruct.*;
import vn.gov.moit.domain.Status;
import vn.gov.moit.service.dto.StatusDTO;

/**
 * Mapper for the entity {@link Status} and its DTO {@link StatusDTO}.
 */
@Mapper(componentModel = "spring")
public interface StatusMapper extends EntityMapper<StatusDTO, Status> {}
