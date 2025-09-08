package vn.gov.moit.service.mapper;

import org.mapstruct.*;
import vn.gov.moit.domain.NswStatus;
import vn.gov.moit.service.dto.NswStatusDTO;

/**
 * Mapper for the entity {@link NswStatus} and its DTO {@link NswStatusDTO}.
 */
@Mapper(componentModel = "spring")
public interface NswStatusMapper extends EntityMapper<NswStatusDTO, NswStatus> {}
