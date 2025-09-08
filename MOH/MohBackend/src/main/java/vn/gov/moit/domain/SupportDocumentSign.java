package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/**
 * Thông tin ký văn bản tài liệu đính kèm
 */
@Entity
@Table(name = "support_document_sign")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SupportDocumentSign implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    /**
     * cờ đánh dấu là đã văn bản đã được ký hay chưa
     */
    @Column(name = "is_sign")
    private Boolean isSign = false;

    /**
     * thời gian ký
     */
    @Column(name = "sign_time")
    private Instant signTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "document", "created", "modified", "userSigns" }, allowSetters = true)
    private SupportDocument supportDocument;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(
        value = { "organization", "rank", "userGroups", "roles", "steps", "stepInProcesses", "stepDocs" },
        allowSetters = true
    )
    private User user;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public UUID getId() {
        return this.id;
    }

    public SupportDocumentSign id(UUID id) {
        this.setId(id);
        return this;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Boolean getIsSign() {
        return this.isSign;
    }

    public SupportDocumentSign isSign(Boolean isSign) {
        this.setIsSign(isSign);
        return this;
    }

    public void setIsSign(Boolean isSign) {
        this.isSign = isSign;
    }

    public Instant getSignTime() {
        return this.signTime;
    }

    public SupportDocumentSign signTime(Instant signTime) {
        this.setSignTime(signTime);
        return this;
    }

    public void setSignTime(Instant signTime) {
        this.signTime = signTime;
    }

    public SupportDocument getSupportDocument() {
        return this.supportDocument;
    }

    public void setSupportDocument(SupportDocument supportDocument) {
        this.supportDocument = supportDocument;
    }

    public SupportDocumentSign supportDocument(SupportDocument supportDocument) {
        this.setSupportDocument(supportDocument);
        return this;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public SupportDocumentSign user(User user) {
        this.setUser(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SupportDocumentSign)) {
            return false;
        }
        return getId() != null && getId().equals(((SupportDocumentSign) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SupportDocumentSign{" +
            "id=" + getId() +
            ", isSign='" + getIsSign() + "'" +
            ", signTime='" + getSignTime() + "'" +
            "}";
    }
}
