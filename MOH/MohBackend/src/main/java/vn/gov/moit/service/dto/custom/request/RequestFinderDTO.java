package vn.gov.moit.service.dto.custom.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import vn.gov.moit.service.dto.EditPendingLicenseDTO;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "thông tin yêu cầu hồ sơ")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class RequestFinderDTO {
    private UUID id;
    private String action;
    private String type;
    private String requestUsername;
    private String requestAction;
    private List<EditPendingLicenseDTO> editPendingLicenseDTOS;
    private String approveUsername;
    private String approveAction;
    private String status;
}
