package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.StepStatus;
import vn.gov.moit.domain.User;
import vn.gov.moit.repository.StepStatusRepository;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.custom.IStepStatusCustomService;
import vn.gov.moit.service.custom.search.ISearchCustomService;
import vn.gov.moit.service.dto.StepStatusDTO;
import vn.gov.moit.service.dto.custom.request.search.StepStatusSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.mapper.StepStatusMapper;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class StepStatusCustomServiceImpl implements IStepStatusCustomService {

    StepStatusRepository stepStatusRepository;
    StepStatusMapper stepStatusMapper;

    JwtService jwtService;
    ISearchCustomService searchCustomService;

    @Override
    @Transactional
    public StepStatusDTO create(StepStatusDTO stepStatusDTO) {
        log.debug("Request to save StepStatus : {}", stepStatusDTO);
        StepStatus stepStatus = stepStatusMapper.toEntity(stepStatusDTO);

        User currentUser = this.jwtService.getCurrentUser();
        Instant now = Instant.now();
        stepStatus.setCreated(currentUser);
        stepStatus.setCreatedName(currentUser.getFullName());
        stepStatus.setCreatedDate(now);
        stepStatus.setModified(currentUser);
        stepStatus.setModifiedName(currentUser.getFullName());
        stepStatus.setModifiedDate(now);
        stepStatus.setIsDeleted(false);

        stepStatus = stepStatusRepository.save(stepStatus);
        return stepStatusMapper.toDto(stepStatus);
    }

    @Override
    @Transactional
    public StepStatusDTO update(StepStatusDTO stepStatusDTO) {
        log.debug("Request to update StepStatus : {}", stepStatusDTO);
        StepStatus oldStepStatus = this.stepStatusRepository.findById(stepStatusDTO.getId()).orElseThrow();

        User currentUser = this.jwtService.getCurrentUser();
        Instant now = Instant.now();
        StepStatus stepStatus = this.stepStatusMapper.toEntity(stepStatusDTO);
        stepStatus.setCreated(oldStepStatus.getCreated());
        stepStatus.setCreatedName(oldStepStatus.getCreated() != null ? oldStepStatus.getCreated().getFullName() : null );
        stepStatus.setCreatedDate(now);
        stepStatus.setModified(currentUser);
        stepStatus.setModifiedName(currentUser.getFullName());
        stepStatus.setModifiedDate(now);

        stepStatus = this.stepStatusRepository.save(stepStatus);
        return this.stepStatusMapper.toDto(stepStatus);
    }

    @Override
    @Transactional
    public boolean delete(UUID id) {
        log.debug("Request to delete StepStatus : {}", id);
        StepStatus stepStatus = this.stepStatusRepository.findById(id).orElseThrow();
        stepStatus.setIsDeleted(true);
        User currentUser = this.jwtService.getCurrentUser();
        stepStatus.setDeleted(currentUser);
        stepStatus.setDeletedName(currentUser.getFullName());
        stepStatus.setDeletedDate(Instant.now());
        this.stepStatusRepository.save(stepStatus);

        return true;
    }

    @Override
    @Transactional
    public boolean restore(UUID id) {
        log.debug("Request to restore StepStatus : {}", id);
        StepStatus stepStatus = this.stepStatusRepository.findById(id).orElseThrow();
        stepStatus.setIsDeleted(false);
        User currentUser = this.jwtService.getCurrentUser();
        stepStatus.setDeleted(currentUser);
        stepStatus.setDeletedName(currentUser.getFullName());
        stepStatus.setDeletedDate(Instant.now());
        this.stepStatusRepository.save(stepStatus);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<StepStatusDTO> getAll(Boolean isDeleted) {
        log.debug("getAll(isDeleted: {}): ", isDeleted);
        List<StepStatus> stepStatusList;
        if(isDeleted == null){
            stepStatusList = this.stepStatusRepository.findAll();
        }else{
            stepStatusList = this.stepStatusRepository.findAllByIsDeleted(isDeleted);
        }
        return this.stepStatusMapper.toDto(stepStatusList);
    }

    @Override
    @Transactional(readOnly = true)
    public StepStatusDTO getById(UUID id) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage search(StepStatusSearchDto stepStatusSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("search(stepStatusSearchDto: {}, pageable: {}, listFieldExplain: {}): ", stepStatusSearchDto, pageable, explainFields);
        return this.searchCustomService.simpleSearch(StepStatus.class, stepStatusSearchDto, false, null, StepStatusDTO.class, pageable, explainFields);
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage searchAll(StepStatusSearchDto stepStatusSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("searchAll(stepStatusSearchDto: {}, pageable: {}, listFieldExplain: {}): ", stepStatusSearchDto, pageable, explainFields);
        return this.searchCustomService.simpleSearch(StepStatus.class, stepStatusSearchDto, true, null, StepStatusDTO.class, pageable, explainFields);
    }
}
