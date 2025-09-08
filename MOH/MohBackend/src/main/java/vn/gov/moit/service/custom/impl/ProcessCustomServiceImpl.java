package vn.gov.moit.service.custom.impl;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.StatusDeleteQueryEnum;
import vn.gov.moit.domain.*;
import vn.gov.moit.domain.Process;
import vn.gov.moit.domain.enumeration.LoaiQuyTrinhEnum;
import vn.gov.moit.repository.ProcessRepository;
import vn.gov.moit.repository.StepInProcessRepository;
import vn.gov.moit.security.jwt.JwtService;
import vn.gov.moit.service.custom.IProcessCustomService;
import vn.gov.moit.service.custom.search.ISearchCustomService;
import vn.gov.moit.service.dto.ProcessDTO;
import vn.gov.moit.service.dto.StepInProcessDTO;
import vn.gov.moit.service.dto.custom.request.CreateUpdateProcessDto;
import vn.gov.moit.service.dto.custom.request.search.ProcessSearchDto;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.mapper.ProcessMapper;
import vn.gov.moit.service.mapper.StepInProcessMapper;
import vn.gov.moit.service.mapper.custom.ProcessCustomMapper;

@AllArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Service
public class ProcessCustomServiceImpl implements IProcessCustomService {

    ProcessRepository processRepository;
    ProcessMapper processMapper;
    StepInProcessRepository stepInProcessRepository;
    StepInProcessMapper stepInProcessMapper;
    ProcessCustomMapper processCustomMapper;

    ISearchCustomService searchCustomService;
    JwtService jwtService;

    @Override
    @Transactional(readOnly = true)
    public List<ProcessDTO> getAll() {
        log.debug("getAll(): ");
        return this.processRepository.findAll().stream().map(this.processMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProcessDTO createUpdateProcess(CreateUpdateProcessDto createUpdateProcessDto) {
        log.debug("createProcess(CreateUpdateProcessDto: {}): ", createUpdateProcessDto);

        Instant now = Instant.now();
        User currentUser = this.jwtService.getCurrentUser();

        // save, update Process \\
        Process process = this.processCustomMapper.toEntity(createUpdateProcessDto);

        process.setIsDeleted(false);
        process.setIsActivated(true);
        if (process.getId() == null) {
            process.setCreated(currentUser);
            process.setCreatedDate(now);
            process.setCreatedName(currentUser.getFullName());
        }
        process.setModified(currentUser);
        process.setModifiedDate(now);
        process.setModifiedName(currentUser.getFullName());

        // nếu là quy trình điều chỉnh giấy phép hoặc thu hồi giấy phép thì cần lưu thông tin nguời có thể gửi yêu cầu
        if (
            LoaiQuyTrinhEnum.QuyTrinhDieuChinhGiayPhep.equals(process.getLoaiQuyTrinh()) ||
            LoaiQuyTrinhEnum.QuyTrinhThuHoiGiayPhep.equals(process.getLoaiQuyTrinh())
        ) {
            process.setUserGroups(
                createUpdateProcessDto
                    .getUserGroupList()
                    .stream()
                    .map(ele -> {
                        UserGroup userGroup = new UserGroup();
                        userGroup.setId(ele.getId());
                        return userGroup;
                    })
                    .collect(Collectors.toSet())
            );
        }

        process = this.processRepository.save(process);

        // save update StepInProcess \\
        List<StepInProcess> stepInProcesses = new ArrayList<>();
        int stt = 0;
        int finalStepStt = createUpdateProcessDto.getStepInProcesses().size();
        boolean isHasFinalInBranch = false; // cờ đánh dấu finalStep đã nằm trong luồng rẽ nhánh -> các Step ở Root ko phải là finalStep

        for (StepInProcessDTO stepInProcessDTO : createUpdateProcessDto.getStepInProcesses()) {
            stepInProcessDTO.setSttInProcess(++stt);

            StepInProcess stepInProcess = this.stepInProcessMapper.toEntity(stepInProcessDTO);
            stepInProcess.setProcess(process);
            stepInProcess.setIsFinalStep(false);

            stepInProcess = this.stepInProcessRepository.save(stepInProcess);
            stepInProcesses.add(stepInProcess);

            if (stepInProcessDTO.getIsHasBranching() != null && stepInProcessDTO.getIsHasBranching()) {
                int sttPass = stt;
                int sttFinalStepBranchPass = sttPass + stepInProcessDTO.getBranchDocPass().size();
                for (StepInProcessDTO stepInProcessDTOBranchPass : stepInProcessDTO.getBranchDocPass()) {
                    StepInProcess stepInProcessBranchPass = this.stepInProcessMapper.toEntity(stepInProcessDTOBranchPass);
                    stepInProcessBranchPass.setRootStepId(stepInProcess.getId());
                    stepInProcessBranchPass.setIsDocPass(true);
                    stepInProcessBranchPass.setIsHasBranching(false);
                    stepInProcessBranchPass.setSttInProcess(++sttPass);
                    stepInProcessBranchPass.setProcess(process);
                    stepInProcessBranchPass.setIsFinalStep(sttPass == sttFinalStepBranchPass);
                    stepInProcesses.add(stepInProcessBranchPass);

                    isHasFinalInBranch = isHasFinalInBranch || stepInProcessBranchPass.getIsFinalStep();
                }

                int sttFail = stt;
                int sttFinalStepBranchFail = sttPass + stepInProcessDTO.getBranchDocFail().size();
                for (StepInProcessDTO stepInProcessDTOBranchFail : stepInProcessDTO.getBranchDocFail()) {
                    StepInProcess stepInProcessBranchFail = this.stepInProcessMapper.toEntity(stepInProcessDTOBranchFail);
                    stepInProcessBranchFail.setRootStepId(stepInProcess.getId());
                    stepInProcessBranchFail.setIsDocPass(false);
                    stepInProcessBranchFail.setIsHasBranching(false);
                    stepInProcessBranchFail.setSttInProcess(++sttFail);
                    stepInProcessBranchFail.setProcess(process);
                    stepInProcessBranchFail.setIsFinalStep(sttFail == sttFinalStepBranchFail);
                    stepInProcesses.add(stepInProcessBranchFail);

                    isHasFinalInBranch = isHasFinalInBranch || stepInProcessBranchFail.getIsFinalStep();
                }
            }
        }

        // nếu chưa có finalStep -> ko có quy trình rẽ nhánh cần update lại bước cuối của quy trình Root để đánh dấu finalStep
        if (!isHasFinalInBranch) {
            stepInProcesses
                .stream()
                .forEach(ele -> {
                    if (ele.getSttInProcess() == finalStepStt) ele.setIsFinalStep(true);
                });
        }

        this.stepInProcessRepository.saveAll(stepInProcesses);

        // Xóa các bước cũ không có trong dữ liệu mới
        if (process.getId() != null) {
            Set<UUID> stepInProcessNewIds = stepInProcesses.stream().map(ele -> ele.getId()).collect(Collectors.toSet());
            List<StepInProcess> listStepInProcessRemove =
                this.stepInProcessRepository.findAllByProcess_Id(process.getId())
                    .stream()
                    .filter(stepInProcess -> {
                        return !stepInProcessNewIds.contains(stepInProcess.getId());
                    })
                    .collect(Collectors.toList());
            this.stepInProcessRepository.deleteAllById(
                    listStepInProcessRemove.stream().map(ele -> ele.getId()).collect(Collectors.toList())
                );
        }

        return this.processMapper.toDto(process);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProcessDTO> customFindAll(StatusDeleteQueryEnum statusDeleted, Pageable pageable) {
        log.debug("findAll(pageable: {}): ", pageable);
        if (statusDeleted == null || statusDeleted.equals(StatusDeleteQueryEnum.NOT_DELETED)) {
            return processRepository.findAllByIsDeleted(false, pageable).map(processMapper::toDto);
        } else if (StatusDeleteQueryEnum.DELETED.equals(statusDeleted)) {
            return processRepository.findAllByIsDeleted(true, pageable).map(processMapper::toDto);
        } else {
            return processRepository.findAll(pageable).map(processMapper::toDto);
        }
    }

    @Override
    @Transactional
    public void customDelete(UUID id) {
        log.debug("customDelete(id: {}): ", id);
        Process process = this.processRepository.findById(id).orElseThrow(() -> new RuntimeException("Process not found!"));
        User currentUser = this.jwtService.getCurrentUser();
        process.setIsDeleted(true);
        process.setDeleted(currentUser);
        process.setDeletedName(currentUser.getFullName());
        process.setDeletedDate(Instant.now());

        this.processRepository.save(process);
    }

    @Override
    @Transactional
    public void customRestore(UUID id) {
        log.debug("customRestore(id: {}): ", id);
        Process process = this.processRepository.findById(id).orElseThrow(() -> new RuntimeException("Process not found!"));
        process.setIsDeleted(false);
        process.setDeleted(null);
        process.setDeletedName(null);
        process.setDeletedDate(null);

        this.processRepository.save(process);
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage search(ProcessSearchDto processSearchDto, Pageable pageable, String... explainFields)
        throws ExecutionException, InterruptedException {
        log.debug("search(processSearchDto: {}, pageable: {}, explainFields: {}): ", processSearchDto, pageable, explainFields);
        return this.searchCustomService.simpleSearch(
                Process.class,
                processSearchDto,
                false,
                null,
                ProcessDTO.class,
                pageable,
                explainFields
            );
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage searchAll(ProcessSearchDto processSearchDto, Pageable pageable, String... explainFields)
        throws ExecutionException, InterruptedException {
        log.debug("searchAll(processSearchDto: {}, pageable: {}, explainFields: {}): ", processSearchDto, pageable, explainFields);
        return this.searchCustomService.simpleSearch(
                Process.class,
                processSearchDto,
                true,
                Arrays.asList(Process_.LOAI_QUY_TRINH),
                ProcessDTO.class,
                pageable,
                explainFields
            );
    }
}
