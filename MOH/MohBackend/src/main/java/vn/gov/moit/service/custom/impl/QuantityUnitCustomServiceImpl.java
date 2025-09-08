package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.repository.QuantityUnitRepository;
import vn.gov.moit.service.custom.IQuantityUnitCustomService;
import vn.gov.moit.service.dto.QuantityUnitDTO;
import vn.gov.moit.service.mapper.QuantityUnitMapper;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class QuantityUnitCustomServiceImpl implements IQuantityUnitCustomService {

    QuantityUnitRepository quantityUnitRepository;
    QuantityUnitMapper quantityUnitMapper;

    @Override
    @Transactional(readOnly = true)
    public QuantityUnitDTO getByCode(String code) {
        log.debug("getByCode(code: {}): ", code);
        return this.quantityUnitMapper.toDto(this.quantityUnitRepository.findByCode(code).orElse(null));
    }
}
