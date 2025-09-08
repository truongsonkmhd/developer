package vn.gov.moit.service.mapper;

import org.mapstruct.*;
import vn.gov.moit.domain.BankInfomation;
import vn.gov.moit.service.dto.BankInfomationDTO;

/**
 * Mapper for the entity {@link BankInfomation} and its DTO {@link BankInfomationDTO}.
 */
@Mapper(componentModel = "spring")
public interface BankInfomationMapper extends EntityMapper<BankInfomationDTO, BankInfomation> {}
