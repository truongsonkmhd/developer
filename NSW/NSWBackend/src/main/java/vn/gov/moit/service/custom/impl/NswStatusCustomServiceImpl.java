package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.repository.NswStatusRepository;
import vn.gov.moit.service.custom.INswStatusCustomService;
import vn.gov.moit.service.dto.NswStatusDTO;
import vn.gov.moit.service.mapper.NswStatusMapper;

import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class NswStatusCustomServiceImpl implements INswStatusCustomService {

    NswStatusRepository nswStatusRepository;
    NswStatusMapper nswStatusMapper;

    @Override
    @Transactional(readOnly = true)
    public List<NswStatusDTO> getAll() {
        log.debug("getAll(): ");
        return this.nswStatusRepository.findAll().stream().map(this.nswStatusMapper::toDto).collect(Collectors.toList());
    }
}
