package vn.gov.moit.service.dto;

import jakarta.persistence.*;
import lombok.*;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.RequestRetrieveLicense;
import vn.gov.moit.domain.User;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RetrieveLicenseProcessHistoryDTO {

    private UUID id;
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

}
