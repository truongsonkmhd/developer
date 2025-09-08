package vn.gov.moit.service.dto;

import lombok.*;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.enumeration.RequestEditStatusEnum;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RequestEditLicenseDTO {

    private UUID id;
    private String action;
    private Integer sttExecution;
    private String requestUserName;
    private Instant processingTimeRequest;
    private String approveUserName;
    private Instant processingTimeApprove;
    private String docDataEdit;
    private String docData;
    private RequestEditStatusEnum status;
    private String reason;
}
