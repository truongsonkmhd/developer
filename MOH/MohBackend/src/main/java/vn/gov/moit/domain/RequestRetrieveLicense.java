package vn.gov.moit.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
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
@Table(name = "request_retrieve_license")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class RequestRetrieveLicense {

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
     * lý do
     */
    @Column(name = "reason")
    private String reason;

    /**
     * tài liệu
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", referencedColumnName = "id")
    private Document document;

    @OneToMany(mappedBy = "requestRetrieveLicense", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties("requestRetrieveLicense")
    private Set<RetrieveLicenseProcessHistory> retrieveLicenseProcessHistories;
}
