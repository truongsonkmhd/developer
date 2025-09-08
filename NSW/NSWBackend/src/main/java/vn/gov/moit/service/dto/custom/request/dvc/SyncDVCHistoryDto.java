package vn.gov.moit.service.dto.custom.request.dvc;

import vn.gov.moit.domain.enumeration.QueueStatus;
import vn.gov.moit.domain.enumeration.SyncActionType;

import java.time.Instant;

public class SyncDVCHistoryDto {

    private String id;
    private QueueStatus status;
    private Integer retryCount;
    private String errorMessage;
    private Instant createAt;
    private Instant updateAt;
    private Integer priority;
    private String nswCode;
    private SyncActionType syncActionType;
    private String queueName;
    private Integer flag;

    public SyncDVCHistoryDto() {
    }

    public SyncDVCHistoryDto(String id, Integer flag, String queueName, SyncActionType syncActionType, String nswCode, Integer priority, Instant updateAt, Instant createAt, String errorMessage, Integer retryCount, QueueStatus status) {
        this.id = id;
        this.flag = flag;
        this.queueName = queueName;
        this.syncActionType = syncActionType;
        this.nswCode = nswCode;
        this.priority = priority;
        this.updateAt = updateAt;
        this.createAt = createAt;
        this.errorMessage = errorMessage;
        this.retryCount = retryCount;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Integer getFlag() {
        return flag;
    }

    public void setFlag(Integer flag) {
        this.flag = flag;
    }

    public String getQueueName() {
        return queueName;
    }

    public void setQueueName(String queueName) {
        this.queueName = queueName;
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

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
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
}
