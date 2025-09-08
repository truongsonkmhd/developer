package vn.gov.moit.service.dto.custom;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;

/**
 * DTO for {@link vn.gov.moit.domain.Document09}
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Document09Dto implements Serializable,HasDetailAttachmentDto {
    Long id;
    /*số bản công bố sản phẩm*/
    String productAnnouncementNumber;
    /*số giấy ATTP*/
    String certATTPNumber;
    /*nơi cấp giấy ATTP*/
    String certATTPIssuedBy;
    /*ngày cấp giấy ATTP*/
    Instant certATTPIssuedDate;
    /*tên sản phẩm*/
    String productName;
    /*thành phần*/
    String ingredients;
    /*chỉ tiêu chất lượng*/
    List<QualityIndicatorsDto> qualityIndicators;
    /*thời hạn sử dụng*/
    String productExpiryDate;
    /*quy cách đóng gói và chất liệu bao bì*/
    @Size(max = 500, message = "Không được quá 500 ký tự")
    String packageInfo;
    /*tên và địa chỉ cơ sở sản xuất*/
    @Size(max = 500, message = "Không được quá 500 ký tự")
    String productionAddress;
    /*Quy chuẩn kỹ thuật quốc gia số*/
    String nationalTechnicalRegulations;
    /*Thông tư của các bộ, ngành*/
    String circularsOfMinistriesAndBranches;
    /*Quy chuẩn kỹ thuật địa phương*/
    String localTechnicalStandards;
    /*Tiêu chuẩn quốc gia*/
    String nationalStandard;
    /*Tiêu chuẩn của Ủy ban tiêu chuẩn thực phẩm quốc tế (Codex), Tiêu chuẩn khu vực, Tiêu chuẩn nước ngoài*/
    String internationalStandards;
    /*Tiêu chuẩn nhà sản xuất đính kèm*/
    String manufacturerStandards;
    /*Tài liệu đính kèm*/
    List<DocumentDetailAttachmentsDto> documentDetailAttachmentsDto;
}
