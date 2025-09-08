package vn.gov.moit.service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.RetrieveLicenseProcessHistory;
import vn.gov.moit.domain.User;
import vn.gov.moit.domain.enumeration.RequestEditStatusEnum;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RequestRetrieveLicenseDTO {

    private UUID id;
    private String action;
    private Integer sttExecution;
    private String requestUserName;
    private Instant processingTimeRequest;
    private String approveUserName;
    private Instant processingTimeApprove;
    private RequestEditStatusEnum status;
    private String reason;
}
