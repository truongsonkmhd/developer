package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.*;
import vn.gov.moit.domain.enumeration.LoaiQuyTrinhEnum;

/**
 * A DTO for the {@link vn.gov.moit.domain.ProcessDoc} entity.
 */
@Schema(description = "quy trình của Hồ Sơ (clone lại Process)")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProcessDocDTO implements Serializable {

    private UUID id;

    @Schema(description = "tên quy trình")
    private String code;

    @Schema(description = "mã quy trình")
    private String name;

    @Schema(description = "loại quy trình")
    private LoaiQuyTrinhEnum loaiQuyTrinh;

    private StepStatusDTO initStepStatus;

    private StepStatusDTO initNSWWithDrawStatus;

    private StepStatusDTO approveNSWWithDrawStatus;

    private StepStatusDTO initNSWEditStatus;

    private StepStatusDTO approveNSWEditStatus;

    private StepStatusDTO recievePaidInfoNswStatus;

    private Set<UserGroupDTO> userGroupList = new HashSet<>();

    private List<StepDocDTO> stepInProcesses = new ArrayList<>();

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LoaiQuyTrinhEnum getLoaiQuyTrinh() {
        return loaiQuyTrinh;
    }

    public void setLoaiQuyTrinh(LoaiQuyTrinhEnum loaiQuyTrinh) {
        this.loaiQuyTrinh = loaiQuyTrinh;
    }

    public StepStatusDTO getInitStepStatus() {
        return initStepStatus;
    }

    public void setInitStepStatus(StepStatusDTO initStepStatus) {
        this.initStepStatus = initStepStatus;
    }

    public StepStatusDTO getInitNSWWithDrawStatus() {
        return initNSWWithDrawStatus;
    }

    public void setInitNSWWithDrawStatus(StepStatusDTO initNSWWithDrawStatus) {
        this.initNSWWithDrawStatus = initNSWWithDrawStatus;
    }

    public StepStatusDTO getApproveNSWWithDrawStatus() {
        return approveNSWWithDrawStatus;
    }

    public void setApproveNSWWithDrawStatus(StepStatusDTO approveNSWWithDrawStatus) {
        this.approveNSWWithDrawStatus = approveNSWWithDrawStatus;
    }

    public StepStatusDTO getInitNSWEditStatus() {
        return initNSWEditStatus;
    }

    public void setInitNSWEditStatus(StepStatusDTO initNSWEditStatus) {
        this.initNSWEditStatus = initNSWEditStatus;
    }

    public StepStatusDTO getApproveNSWEditStatus() {
        return approveNSWEditStatus;
    }

    public void setApproveNSWEditStatus(StepStatusDTO approveNSWEditStatus) {
        this.approveNSWEditStatus = approveNSWEditStatus;
    }

    public StepStatusDTO getRecievePaidInfoNswStatus() {
        return recievePaidInfoNswStatus;
    }

    public void setRecievePaidInfoNswStatus(StepStatusDTO recievePaidInfoNswStatus) {
        this.recievePaidInfoNswStatus = recievePaidInfoNswStatus;
    }

    public Set<UserGroupDTO> getUserGroupList() {
        return userGroupList;
    }

    public void setUserGroupList(Set<UserGroupDTO> userGroupList) {
        this.userGroupList = userGroupList;
    }

    public List<StepDocDTO> getStepInProcesses() {
        return stepInProcesses;
    }

    public void setStepInProcesses(List<StepDocDTO> stepInProcesses) {
        this.stepInProcesses = stepInProcesses;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProcessDocDTO)) {
            return false;
        }

        ProcessDocDTO processDocDTO = (ProcessDocDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, processDocDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ProcessDocDTO{" +
            "id='" + getId() + "'" +
            ", code='" + getCode() + "'" +
            ", name='" + getName() + "'" +
            ", loaiQuyTrinh='" + getLoaiQuyTrinh() + "'" +
            ", initStepStatus=" + getInitStepStatus() +
            ", initNSWWithDrawStatus=" + getInitNSWWithDrawStatus() +
            ", approveNSWWithDrawStatus=" + getApproveNSWWithDrawStatus() +
            ", initNSWEditStatus=" + getInitNSWEditStatus() +
            ", approveNSWEditStatus=" + getApproveNSWEditStatus() +
            ", userGroups=" + getUserGroupList() +
            "}";
    }
}
