package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.repository.VehicleRepository;
import vn.gov.moit.service.custom.IVehicleCustomService;
import vn.gov.moit.service.dto.VehicleDTO;
import vn.gov.moit.service.mapper.VehicleMapper;

import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class VehicleCustomServiceImpl implements IVehicleCustomService {

    VehicleRepository vehicleRepository;
    VehicleMapper vehicleMapper;

    @Override
    @Transactional(readOnly = true)
    public VehicleDTO getByCode(String code) {
       log.debug("getByCode(code: {}): ", code);
       return this.vehicleMapper.toDto(this.vehicleRepository.findByCode(code).orElse(null));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleDTO> getAll() {
        log.debug("getAll(): ");
        return this.vehicleRepository.findAll().stream().map(this.vehicleMapper::toDto).collect(Collectors.toList());
    }
}
