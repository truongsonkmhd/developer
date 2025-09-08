package vn.gov.moit.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.gov.moit.constant.RequestLiscenseEnum;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CombinedRequestDTO {
    private UUID id;
    private String documentCode;
    private String documentName;
    private String action;
    private RequestLiscenseEnum type; // "EDIT" hoặc "RETRIEVE"
    private Integer sttExecution;
    private String requestUsername;
    private Instant processingTimeRequest;
    private String status;
    private String reason;
}
