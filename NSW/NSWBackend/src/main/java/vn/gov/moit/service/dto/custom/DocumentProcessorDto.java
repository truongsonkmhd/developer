package vn.gov.moit.service.dto.custom;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import vn.gov.moit.service.dto.DocumentAttachmentDTO;
import vn.gov.moit.service.dto.ProvinceDTO;
import vn.gov.moit.service.dto.StatusDTO;
import vn.gov.moit.service.dto.WardDTO;

import java.io.Serializable;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * DTO for {@link vn.gov.moit.domain.Document}
 */

@Data
@NoArgsConstructor
public class DocumentProcessorDto implements Serializable {
    private UUID id;
    /*Tên công ty*/
    private String companyName;
    /*Mã công ty*/
    private String companyCode;
    private String companyFax;
    private String address;
    private ProvinceDTO province;
    private WardDTO ward;

    private String companyPhoneNumber;
    private String companyEmail;
    private String companyNameSymbol;
    /*mã hồ sơ*/
    private String nswCode;
    private StatusDTO status;
    private String tenThuTuc;
    private String loaiThuTuc;
    /*ngày trả kết quả*/
    private Instant processDeadlineTime;
    private Instant lastModifiedTime;
    private Boolean isCompleted;
    private Instant completedTime;
    /*ngày nộp*/
    private Instant receiveTime;
    private Set<DocumentAttachmentDTO> docAttachmentLists;
    private boolean isHasDocumentResult;
    /*người ký*/
    private String signer;
    /*địa điểm ký*/
    private String signPlace;
    /*chức vụ người ký*/
    private String signerPosition;
    /*ngày ký*/
    private Instant signDate;
    /*tên và địa chỉ chi tiết cơ sở sản xuất*/
    private String productionAddress;
    private ProvinceDTO productionProvince;
    private WardDTO productionWard;
    /*id chữ ký trên file server*/
    private UUID signatureIdInFileServer;
    @Schema(description = "nội dung ảnh chữ ký dạng Bas64")
    @Lob
    @ToString.Exclude
    private String signatureFileBase64Content;

    public boolean getIsHasDocumentResult() {
        return isHasDocumentResult;
    }

    public void setIsHasDocumentResult(boolean isHasDocumentResult) {
        this.isHasDocumentResult = isHasDocumentResult;
    }
}
