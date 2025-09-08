package vn.gov.moit.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "edit_license_prodocss_history")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class EditLicenseProcessHistory implements Serializable {

    @Id
    @GeneratedValue
    @Column(name = "id")
    private UUID id;

    /**
     * tiêu đề
     */
    @Column(name = "title")
    private String title;

    /**
     * nội dung
     */
    @Column(name = "content")
    private String content;

    /**
     * lý do
     */
    @Size(max = 4000)
    @Column(name = "reason")
    private String reason;

    /**
     * loại action
     */
    @Column(name = "action")
    private String action;

    /**
     * số thứ tự thực hiện
     */
    @Column(name = "stt_step")
    private Integer sttStep;

    /**
     * thời gian thực hiện
     */
    @Column(name = "processing_time")
    private Instant processingTime;

    /**
     * thời gian bắt đầu xử lý của bước
     */
    @Column(name = "start_processing_time")
    private Instant startProcessingTime;

    /**
     * tổng thời gian xử lý tính từ lúc chuyển đến bước (tính bằng giờ)
     */
    @Column(name = "total_time_process")
    private Double totalTimeProcess;

    /**
     * dữ liệu cũ
     */
    @Lob
    @Column(name = "old_data")
    private String oldData;

    /**
     * dữ liệu mới
     */
    @Lob
    @Column(name = "new_data")
    private String newData;

    /**
     * exception message
     */
    @Column(name = "exception_message")
    private String exceptionMessage;

    /**
     * exception detail
     */
    @Lob
    @Column(name = "exception_detail")
    private String exceptionDetail;

    /**
     * cờ đánh dấu thực hiện thành công hay thất bại
     */
    @Column(name = "is_success")
    private Boolean isSuccess;

    /**
     * tài liệu
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_edit_license_id", referencedColumnName = "id")
    private RequestEditLicense requestEditLicense;

    /**
     * người thực hiện
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "processor_id", referencedColumnName = "id")
    private User processor;

}
