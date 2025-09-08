package vn.gov.moit.service.custom.impl;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.gov.moit.domain.StepInProcess;
import vn.gov.moit.domain.StepStatus;
import vn.gov.moit.repository.StepInProcessRepository;
import vn.gov.moit.service.custom.IStepInProcessCustomService;
import vn.gov.moit.service.dto.StepInProcessDTO;
import vn.gov.moit.service.mapper.StepInProcessMapper;
import vn.gov.moit.util.CacheUtil;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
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
    public List<StepInProcessDTO> getAllByProcess(UUID processId) {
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

        return listEntity.stream().map(ele -> {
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
    }
}
