package vn.gov.moit.service.custom.impl;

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

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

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
        if(process.getId() == null){
            process.setCreated(currentUser);
            process.setCreatedDate(now);
            process.setCreatedName(currentUser.getFullName());
        }
        process.setModified(currentUser);
        process.setModifiedDate(now);
        process.setModifiedName(currentUser.getFullName());

        // nếu là quy trình điều chỉnh giấy phép hoặc thu hồi giấy phép thì cần lưu thông tin nguời có thể gửi yêu cầu
        if(LoaiQuyTrinhEnum.QuyTrinhDieuChinhGiayPhep.equals(process.getLoaiQuyTrinh()) ||
            LoaiQuyTrinhEnum.QuyTrinhThuHoiGiayPhep.equals(process.getLoaiQuyTrinh())){
            process.setUserGroups(createUpdateProcessDto.getUserGroupList().stream().map(ele -> {
                UserGroup userGroup = new UserGroup();
                userGroup.setId(ele.getId());
                return userGroup;
            }).collect(Collectors.toSet()));
        }

        process = this.processRepository.save(process);

        // save update StepInProcess \\
        List<StepInProcess> stepInProcesses = new ArrayList<>();
        int stt = 0;
        int finalStepStt = createUpdateProcessDto.getStepInProcesses().size();
        for (StepInProcessDTO stepInProcessDTO : createUpdateProcessDto.getStepInProcesses()) {
            stepInProcessDTO.setSttInProcess(++stt);
            StepInProcess stepInProcess = this.stepInProcessMapper.toEntity(stepInProcessDTO);
            stepInProcess.setProcess(process);
            if(stt == finalStepStt){      // nếu là bước cuối
                stepInProcess.setIsFinalStep(true);
            }else{
                stepInProcess.setIsFinalStep(false);
            }
            stepInProcesses.add(stepInProcess);
        }
        // xóa những StepInProcess cũ ko có trong dữ liệu mới gửi lên
        if(process.getId() != null){
            Set<UUID> stepInProcessNewIds = stepInProcesses.stream().map(ele -> ele.getId()).collect(Collectors.toSet());
            List<StepInProcess> listStepInProcessRemove = this.stepInProcessRepository.findAllByProcess_Id(process.getId()).stream().filter(stepInProcess -> {
                return !stepInProcessNewIds.contains(stepInProcess.getId());
            }).collect(Collectors.toList());
            this.stepInProcessRepository.deleteAllById(listStepInProcessRemove.stream().map(ele -> ele.getId()).collect(Collectors.toList()));
        }

        this.stepInProcessRepository.saveAll(stepInProcesses);
        return this.processMapper.toDto(process);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProcessDTO> customFindAll(StatusDeleteQueryEnum statusDeleted, Pageable pageable) {
        log.debug("findAll(pageable: {}): ", pageable);
        if(statusDeleted == null || statusDeleted.equals(StatusDeleteQueryEnum.NOT_DELETED)){
            return processRepository.findAllByIsDeleted(false, pageable).map(processMapper::toDto);
        }else if(StatusDeleteQueryEnum.DELETED.equals(statusDeleted)){
            return processRepository.findAllByIsDeleted(true, pageable).map(processMapper::toDto);
        }else{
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
    public IResponseMessage search(ProcessSearchDto processSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("search(processSearchDto: {}, pageable: {}, explainFields: {}): ", processSearchDto, pageable, explainFields);
        return this.searchCustomService.simpleSearch(Process.class, processSearchDto, false, null, ProcessDTO.class, pageable, explainFields);
    }

    @Override
    @Transactional(readOnly = true)
    public IResponseMessage searchAll(ProcessSearchDto processSearchDto, Pageable pageable, String... explainFields) throws ExecutionException, InterruptedException {
        log.debug("searchAll(processSearchDto: {}, pageable: {}, explainFields: {}): ", processSearchDto, pageable, explainFields);
        return this.searchCustomService.simpleSearch(Process.class, processSearchDto, true, Arrays.asList(Process_.LOAI_QUY_TRINH), ProcessDTO.class, pageable, explainFields);
    }

}
