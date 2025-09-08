package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * A DTO for the {@link vn.gov.moit.domain.LicenseHistory} entity.
 */
@Schema(description = "lịch sử giấy phép")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class LicenseHistoryDTO implements Serializable {

    private UUID id;

    @Schema(description = "thông tin thay đổi dạng JSON")
    @Lob
    private String changeInfo;

    @Schema(description = "thông tin cũ")
    @Lob
    private String oldInfo;

    @Schema(description = "thông tin mới")
    @Lob
    private String newInfo;

    @Schema(description = "Hành Động (Cấp mới, Thu Hồi, Điều Chỉnh)")
    private String action;

    @Schema(description = "tiêu đề lịch sử")
    private String title;

    @Schema(description = "content: nội dung ghi chú")
    private String content;

    @Schema(description = "thời gian thực hiện")
    private Instant actionTime;

    @Schema(description = "tên người thực hiện")
    private String processorName;

    @Schema(description = "mã người thực hiện")
    private String processorCode;

    private LicenseDTO license;

    private UserDTO processor;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getChangeInfo() {
        return changeInfo;
    }

    public void setChangeInfo(String changeInfo) {
        this.changeInfo = changeInfo;
    }

    public String getOldInfo() {
        return oldInfo;
    }

    public void setOldInfo(String oldInfo) {
        this.oldInfo = oldInfo;
    }

    public String getNewInfo() {
        return newInfo;
    }

    public void setNewInfo(String newInfo) {
        this.newInfo = newInfo;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Instant getActionTime() {
        return actionTime;
    }

    public void setActionTime(Instant actionTime) {
        this.actionTime = actionTime;
    }

    public String getProcessorName() {
        return processorName;
    }

    public void setProcessorName(String processorName) {
        this.processorName = processorName;
    }

    public String getProcessorCode() {
        return processorCode;
    }

    public void setProcessorCode(String processorCode) {
        this.processorCode = processorCode;
    }

    public LicenseDTO getLicense() {
        return license;
    }

    public void setLicense(LicenseDTO license) {
        this.license = license;
    }

    public UserDTO getProcessor() {
        return processor;
    }

    public void setProcessor(UserDTO processor) {
        this.processor = processor;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LicenseHistoryDTO)) {
            return false;
        }

        LicenseHistoryDTO licenseHistoryDTO = (LicenseHistoryDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, licenseHistoryDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "LicenseHistoryDTO{" +
            "id='" + getId() + "'" +
            ", changeInfo='" + getChangeInfo() + "'" +
            ", oldInfo='" + getOldInfo() + "'" +
            ", newInfo='" + getNewInfo() + "'" +
            ", action='" + getAction() + "'" +
            ", title='" + getTitle() + "'" +
            ", content='" + getContent() + "'" +
            ", actionTime='" + getActionTime() + "'" +
            ", processorName='" + getProcessorName() + "'" +
            ", processorCode='" + getProcessorCode() + "'" +
            ", license=" + getLicense() +
            ", processor=" + getProcessor() +
            "}";
    }
}
