package vn.gov.moit.domain;

import jakarta.persistence.*;
import vn.gov.moit.domain.enumeration.QueueStatus;
import vn.gov.moit.domain.enumeration.SyncActionType;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "sync_dvc_history")
public class SyncDVCHistory {

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    @Enumerated(EnumType.STRING)
    private QueueStatus status;

    @Column(name = "retry_count")
    private Integer retryCount;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "create_at")
    private Instant createAt;

    @Column(name = "update_at")
    private Instant updateAt;

    private Integer priority;

    @Column(name = "nsw_code")
    private String nswCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "sync_action_type")
    private SyncActionType syncActionType;

    @Column(name = "queue_name")
    private String queueName;

    private Integer flag;

    public SyncDVCHistory() {
    }

    public SyncDVCHistory(UUID id, Integer flag, String queueName, String nswCode, SyncActionType syncActionType, Integer priority, Instant createAt, Instant updateAt, String errorMessage, Integer retryCount, QueueStatus status) {
        this.id = id;
        this.flag = flag;
        this.queueName = queueName;
        this.nswCode = nswCode;
        this.syncActionType = syncActionType;
        this.priority = priority;
        this.createAt = createAt;
        this.updateAt = updateAt;
        this.errorMessage = errorMessage;
        this.retryCount = retryCount;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Integer getFlag() {
        return flag;
    }

    public void setFlag(Integer flag) {
        this.flag = flag;
    }

    public SyncActionType getSyncActionType() {
        return syncActionType;
    }

    public void setSyncActionType(SyncActionType syncActionType) {
        this.syncActionType = syncActionType;
    }

    public String getNswCode() {
        return nswCode;
    }

    public void setNswCode(String nswCode) {
        this.nswCode = nswCode;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public String getQueueName() {
        return queueName;
    }

    public void setQueueName(String queueName) {
        this.queueName = queueName;
    }

    public Instant getUpdateAt() {
        return updateAt;
    }

    public void setUpdateAt(Instant updateAt) {
        this.updateAt = updateAt;
    }

    public Instant getCreateAt() {
        return createAt;
    }

    public void setCreateAt(Instant createAt) {
        this.createAt = createAt;
    }

    public Integer getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }

    public QueueStatus getStatus() {
        return status;
    }

    public void setStatus(QueueStatus status) {
        this.status = status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
