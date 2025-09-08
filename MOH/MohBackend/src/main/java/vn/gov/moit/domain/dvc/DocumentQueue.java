package vn.gov.moit.domain.dvc;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import vn.gov.moit.domain.enumeration.QueueStatus;

@Entity
@Table(name = "document_queue")
public class DocumentQueue {

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    @Column(name = "document_id")
    private UUID documentId;

    private QueueStatus status;

    @Column(name = "retry_count")
    private Integer retryCount;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "create_at")
    private Instant createAt;

    @Column(name = "update_at")
    private Instant updateAt;

    private Instant priority;

    @Column(name = "nsw_code")
    private String nswCode;

    public DocumentQueue() {}

    public DocumentQueue(
        UUID id,
        UUID documentId,
        QueueStatus status,
        Integer retryCount,
        String errorMessage,
        Instant createAt,
        Instant updateAt,
        Instant priority,
        String nswCode
    ) {
        this.id = id;
        this.documentId = documentId;
        this.status = status;
        this.retryCount = retryCount;
        this.errorMessage = errorMessage;
        this.createAt = createAt;
        this.updateAt = updateAt;
        this.priority = priority;
        this.nswCode = nswCode;
    }

    public String getNswCode() {
        return nswCode;
    }

    public void setNswCode(String nswCode) {
        this.nswCode = nswCode;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getDocumentId() {
        return documentId;
    }

    public void setDocumentId(UUID documentId) {
        this.documentId = documentId;
    }

    public QueueStatus getStatus() {
        return status;
    }

    public void setStatus(QueueStatus status) {
        this.status = status;
    }

    public Integer getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Instant getCreateAt() {
        return createAt;
    }

    public void setCreateAt(Instant createAt) {
        this.createAt = createAt;
    }

    public Instant getUpdateAt() {
        return updateAt;
    }

    public void setUpdateAt(Instant updateAt) {
        this.updateAt = updateAt;
    }

    public Instant getPriority() {
        return priority;
    }

    public void setPriority(Instant priority) {
        this.priority = priority;
    }
}
