package vn.gov.moit.service.dto.custom.request.processDocument;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.*;
import vn.gov.moit.constant.ProcessActionDocEnum;
import vn.gov.moit.domain.enumeration.GiveBackRequestStatusEnum;
import vn.gov.moit.domain.enumeration.StatusSendCVC04Enum;
import vn.gov.moit.service.dto.DocumentAttachmentHistoryDTO;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.DocumentPaymentInfoDTO;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateDocumentDto;
import vn.gov.moit.service.dto.custom.request.CreateOrUpdateLicenseDto;
import vn.gov.moit.service.dto.custom.response.file.FileBase64CustomDto;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProcessDocumentDto {

    private UUID documentId;

    @Size(max = 255, message = "Lý do không được quá 255 ký tự")
    private String reason;

    @NotNull(message = "Action không được để trống")
    private ProcessActionDocEnum action;

    private UUID nextUserId;

    private Set<UUID> assignmentUserIds = new HashSet<>(); // th phân công sẽ có dữ liệu trường này

    private CreateOrUpdateLicenseDto license; // th soạn giấy phép sẽ có dữ liệu trường này(thông tin giấy phép muốn tạo hoặc sửa)
    private CreateOrUpdateDocumentDto createOrUpdateDocumentDto; // th soạn hồ sơ sẽ có dữ liệu trường này(thông tin giấy phép sửa một số thông tin của hồ sơ)

    private UUID requestEditDocId; // th đồng ý / từ chối yêu cầu chỉnh sửa hồ sơ sẽ có dữ liệu ở trường này
    private UUID requestWithDrawDocId; // th đồng ý/ từ chối yêu cầu rút hồ sơ sẽ có dữ liệu ở trường này
    private Integer assignStepStt; // th Chuyển tiếp yêu cầu chỉnh sửa hồ sơ hoặc yêu cầu rút hồ sơ sẽ có dữ liệu ở trường này

    @ToString.Exclude
    private String licenseSignedBase64; // dữ liệu giấy phép đã ký dạng Base64

    private StatusSendCVC04Enum statusSendCVC04; // trạng thái gửi công văn sang C04(BCA): chỉ có khi nhập kết quả của C04(BCA) action là UPDATE_RESULT_C04
    private DocumentAttachmentHistoryDTO documentAttachmentHistoryDTO; // file đính kèm
    private UUID giveBackRequestId; // th đồng ý/ từ chối yêu cầu phiếu trình
    private GiveBackRequestStatusEnum statusGiveBack; // trạng thái phiếu trình

    private boolean isDocPass; // Kết quả thẩm định hồ sơ (true: ĐẠT || false: KHÔNG ĐẠT)
    private List<FileBase64CustomDto> supportDocumentSignedDataList; // th ký số (ký số những văn bản nào)

    private Set<UUID> sharedUserIds = new HashSet<>();      // TH chia sẻ hồ sơ sẽ có dữ liệu trường này

    private Set<UUID> supportDocumentIds = new HashSet<>(); // TH trả kêt quả, đánh dấu file cần trả cho doanh nghiệp

    // GETER | SETTER
    public boolean getIsDocPass() {
        return isDocPass;
    }

    public void setIsDocPass(boolean isDocPass) {
        this.isDocPass = isDocPass;
    }
}
