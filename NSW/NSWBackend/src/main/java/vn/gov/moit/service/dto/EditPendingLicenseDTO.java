package vn.gov.moit.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "thông tin hồ sơ soạn giấy phép")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class EditPendingLicenseDTO {
    private String title;
    private String content;
    private String reason;
    private String action;
    private Integer sttStep;
    private Instant processingTime;
    private Instant startProcessingTime;
    private Double totalTimeProcess;
    private String oldData;
    private String newData;
    private String exceptionMessage;
    private String exceptionDetail;
    private Boolean isSuccess;
    private String userName;
    private String fullName;
}
