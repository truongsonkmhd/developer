package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/**
 * lịch sử giấy phép
 */
@Entity
@Table(name = "license_history")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class LicenseHistory implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    /**
     * thông tin thay đổi dạng JSON
     */
    @Lob
    @Column(name = "change_info")
    private String changeInfo;

    /**
     * thông tin cũ
     */
    @Lob
    @Column(name = "old_info")
    private String oldInfo;

    /**
     * thông tin mới
     */
    @Lob
    @Column(name = "new_info")
    private String newInfo;

    /**
     * Hành Động (Cấp mới, Thu Hồi, Điều Chỉnh)
     */
    @Column(name = "action")
    private String action;

    /**
     * tiêu đề lịch sử
     */
    @Column(name = "title")
    private String title;

    /**
     * content: nội dung ghi chú
     */
    @Column(name = "content")
    private String content;

    /**
     * thời gian thực hiện
     */
    @Column(name = "action_time")
    private Instant actionTime;

    /**
     * tên người thực hiện
     */
    @Column(name = "processor_name")
    private String processorName;

    /**
     * mã người thực hiện
     */
    @Column(name = "processor_code")
    private String processorCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "borderGateLists", "issuedBy", "created", "modified", "drugPrecursorLists", "document" },
        allowSetters = true
    )
    private License license;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "organization", "rank", "userGroups", "roles", "steps", "stepInProcesses", "stepDocs" },
        allowSetters = true
    )
    private User processor;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public LicenseHistory id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getChangeInfo() {
        return this.changeInfo;
    }

    public LicenseHistory changeInfo(String changeInfo) {
        this.setChangeInfo(changeInfo);
        return this;
    }

    public void setChangeInfo(String changeInfo) {
        this.changeInfo = changeInfo;
    }

    public String getOldInfo() {
        return this.oldInfo;
    }

    public LicenseHistory oldInfo(String oldInfo) {
        this.setOldInfo(oldInfo);
        return this;
    }

    public void setOldInfo(String oldInfo) {
        this.oldInfo = oldInfo;
    }

    public String getNewInfo() {
        return this.newInfo;
    }

    public LicenseHistory newInfo(String newInfo) {
        this.setNewInfo(newInfo);
        return this;
    }

    public void setNewInfo(String newInfo) {
        this.newInfo = newInfo;
    }

    public String getAction() {
        return this.action;
    }

    public LicenseHistory action(String action) {
        this.setAction(action);
        return this;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getTitle() {
        return this.title;
    }

    public LicenseHistory title(String title) {
        this.setTitle(title);
        return this;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return this.content;
    }

    public LicenseHistory content(String content) {
        this.setContent(content);
        return this;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Instant getActionTime() {
        return this.actionTime;
    }

    public LicenseHistory actionTime(Instant actionTime) {
        this.setActionTime(actionTime);
        return this;
    }

    public void setActionTime(Instant actionTime) {
        this.actionTime = actionTime;
    }

    public String getProcessorName() {
        return this.processorName;
    }

    public LicenseHistory processorName(String processorName) {
        this.setProcessorName(processorName);
        return this;
    }

    public void setProcessorName(String processorName) {
        this.processorName = processorName;
    }

    public String getProcessorCode() {
        return this.processorCode;
    }

    public LicenseHistory processorCode(String processorCode) {
        this.setProcessorCode(processorCode);
        return this;
    }

    public void setProcessorCode(String processorCode) {
        this.processorCode = processorCode;
    }

    public License getLicense() {
        return this.license;
    }

    public void setLicense(License license) {
        this.license = license;
    }

    public LicenseHistory license(License license) {
        this.setLicense(license);
        return this;
    }

    public User getProcessor() {
        return this.processor;
    }

    public void setProcessor(User user) {
        this.processor = user;
    }

    public LicenseHistory processor(User user) {
        this.setProcessor(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LicenseHistory)) {
            return false;
        }
        return getId() != null && getId().equals(((LicenseHistory) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "LicenseHistory{" +
            "id=" + getId() +
            ", changeInfo='" + getChangeInfo() + "'" +
            ", oldInfo='" + getOldInfo() + "'" +
            ", newInfo='" + getNewInfo() + "'" +
            ", action='" + getAction() + "'" +
            ", title='" + getTitle() + "'" +
            ", content='" + getContent() + "'" +
            ", actionTime='" + getActionTime() + "'" +
            ", processorName='" + getProcessorName() + "'" +
            ", processorCode='" + getProcessorCode() + "'" +
            "}";
    }
}
