package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;
import vn.gov.moit.domain.enumeration.RequestEditStatusEnum;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "request_edit_license")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class RequestEditLicense {

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    /**
     * loại action
     */
    @Column(name = "action")
    private String action;

    /**
     * số thứ tự lần thực hiện
     */
    @Column(name = "stt_execution")
    private Integer sttExecution;

    /**
     * người gửi
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_user_id", referencedColumnName = "id")
    private User requestUser;

    /**
     * thời gian thực hiện gửi
     */
    @Column(name = "processing_time_request")
    private Instant processingTimeRequest;

    /**
     * người duyệt
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approve_user_id", referencedColumnName = "id")
    private User approveUser;

    /**
     * thời gian thực hiện duyệt
     */
    @Column(name = "processing_time_approve")
    private Instant processingTimeApprove;

    /**
     * trạng thái
     */
    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private RequestEditStatusEnum status;

    /**
     * dữ liệu hồ sơ license chỉnh sửa (dữ liệu của bộ hồ sơ sau khi chỉnh sửa theo dạng JSON)
     */
    @Lob
    @Column(name = "doc_data_edit")
    private String docDataEdit;

    /**
     * dữ liệu của hồ sơ hồ sơ license trước thời điểm thực hiện yêu cầu chỉnh sửa (lưu dạng JSON)
     */
    @Lob
    @Column(name = "doc_data")
    private String docData;

    /**
     * dữ liệu hồ sơ document chỉnh sửa (dữ liệu của bộ hồ sơ sau khi chỉnh sửa theo dạng JSON)
     */
    @Lob
    @Column(name = "document_data_edit")
    private String documentDataEdit;

    /**
     * dữ liệu của hồ sơ hồ sơ document trước thời điểm thực hiện yêu cầu chỉnh sửa (lưu dạng JSON)
     */
    @Lob
    @Column(name = "document_data")
    private String documentData;

    /**
     * lý do
     */
    @Column(name = "reason")
    @Size(max = 4000)
    private String reason;

    /**
     * tài liệu
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", referencedColumnName = "id")
    private Document document;

    @OneToMany(mappedBy = "requestEditLicense", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties("requestEditLicense")
    private Set<EditLicenseProcessHistory> editLicenseProcessHistories;

    @OneToMany(mappedBy = "requestEditLicense", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties("requestEditLicense")
    private Set<EditPendingLicense> editPendingLicenses;
}
