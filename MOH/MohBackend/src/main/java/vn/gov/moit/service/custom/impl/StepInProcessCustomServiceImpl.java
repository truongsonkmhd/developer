package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.constant.AppConstant;
import vn.gov.moit.domain.StepInProcess;
import vn.gov.moit.domain.StepStatus;
import vn.gov.moit.repository.StepInProcessRepository;
import vn.gov.moit.service.custom.IStepInProcessCustomService;
import vn.gov.moit.service.dto.StepInProcessDTO;
import vn.gov.moit.service.mapper.StepInProcessMapper;
import vn.gov.moit.util.CacheUtil;

import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;


@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j

@Service
public class StepInProcessCustomServiceImpl implements IStepInProcessCustomService {

    StepInProcessRepository stepInProcessRepository;
    StepInProcessMapper stepInProcessMapper;
    CacheUtil cacheUtil;


    @Override
    @Transactional(readOnly = true)
    public List<StepInProcessDTO>
    getAllByProcess(UUID processId) {
        log.debug("getAllByProcess(processId: {}): ", processId);
        return this.convertToDto(this.stepInProcessRepository.findAllByProcess_Id(processId).stream()
            .sorted((e1, e2) -> e1.getSttInProcess() - e2.getSttInProcess()).toList());
    }


    // utils \\

    /**
     *  chuyển danh sách StepInprocess Entity về Dto có thêm thông tin tên trạng thái từ danh mục (VD lấy thêm trường statusAcceptDoc từ statusIdAcceptDoc, ...)
     * @param listEntity    : danh sách StepInprocess Entity
     * @return  : danh sách StepInProcessDto tương ứng (có thêm dữ liệu về tên trạng thái)
     */
    private List<StepInProcessDTO> convertToDto(List<StepInProcess> listEntity){
        if(listEntity == null) return null;
        // map chứa thông tin id - tên của StepStatus
        Map<UUID, String> MAP_STEPSTATUS_ID__NAME = cacheUtil.getAllStepStatus().stream().collect(Collectors.toMap(StepStatus::getId, StepStatus::getName));

        Field[] declaredFields = StepInProcess.class.getDeclaredFields();
        // danh sách các trường chứa trên của trạng thái(StepStatus) trong object
        List<Field> listFieldStatusOfStepInProcess = Arrays.stream(declaredFields)
            .filter(ele -> ele.getName().startsWith("status")).toList();
        // map  tên các trường statusId... và Field tương ứng
        Map<String, Field> MAP_STEPINPROCESS__STATUSID_FIELD = Arrays.stream(declaredFields)
            .filter(ele -> ele.getName().startsWith("statusId")).collect(Collectors.toMap(Field::getName, ele -> ele));

        listFieldStatusOfStepInProcess.forEach(ele -> ele.setAccessible(true));
        // map tên trường status... và statusId tương ứng
        Map<String, String> MAP_FIELD__NAME_ID = listFieldStatusOfStepInProcess.stream()
            .collect(Collectors.toMap(Field::getName, ele -> ele.getName().replace("status", "statusId")));

        List<StepInProcessDTO> stepInProcessDTOList = listEntity.stream().map(ele -> {
            StepInProcessDTO stepInProcessDTO = this.stepInProcessMapper.toDto(ele);
            listFieldStatusOfStepInProcess.forEach(fieldStatus -> {
                Field statusIdField = MAP_STEPINPROCESS__STATUSID_FIELD.get(MAP_FIELD__NAME_ID.getOrDefault(fieldStatus.getName(), null));
                if(statusIdField != null){
                    try {
                        Object value = statusIdField.get(ele);
                        UUID statusIdValue = null;
                        if(value != null){
                            statusIdValue = UUID.fromString(value.toString());
                        }
                        fieldStatus.set(ele,  MAP_STEPSTATUS_ID__NAME.getOrDefault( statusIdValue , null));
                    } catch (IllegalAccessException ex) {
                        log.error(ex.getMessage(), ex);
                    }
                }
            });
            stepInProcessDTO.setStatusAcceptDoc(MAP_STEPSTATUS_ID__NAME.getOrDefault(stepInProcessDTO.getStatusIdAcceptDoc(), null));
            return stepInProcessDTO;
        }).toList();


        // chuẩn hóa lại kết quả DTO (để quy trình rẽ nhánh vào trong Step tương ứng)
        List<StepInProcessDTO> result = new ArrayList<>();
        stepInProcessDTOList = stepInProcessDTOList.stream().sorted((e1, e2) -> ( (e1.getSttInProcess() != null ? e1.getSttInProcess() : 0) - (e2.getSttInProcess() != null ? e2.getSttInProcess() : 0) ) ).toList();
        for(StepInProcessDTO stepInProcessDTO : stepInProcessDTOList) {
            if(stepInProcessDTO.getRootStepId() != null) {
                StepInProcessDTO rootStep = stepInProcessDTOList.stream().filter(ele -> ele.getId().equals(stepInProcessDTO.getRootStepId())).findFirst()
                    .orElseThrow(() -> new RuntimeException(AppConstant.ExceptionConstant.ExceptionMessage.DATA_IN_OPTIONAL_NOT_FOUND));
                if(stepInProcessDTO.getIsDocPass()){
                    rootStep.getBranchDocPass().add(stepInProcessDTO);
                }else{
                    rootStep.getBranchDocFail().add(stepInProcessDTO);
                }
            }else{
                result.add(stepInProcessDTO);
            }
        }
        return result;
    }

}
