package vn.gov.moit.service.dto.custom.response.statistic;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CompanyInfoStatisticResponseDto {
    UUID id;
    String taxCode;
    String companyName;
    String address;
    String companyPhoneNumber;
    String companyFax;
    String companyEmail;
    String provinceCode;
    String provinceName;
    String districtCode;
    String districtName;
    String wardCode;
    String wardName;
    String representativeName;
    String contactName;
    String contactEmail;
    String contactPhoneNumber;
    String certBussinessRegistryNumber;
    String certBussinessRegistryIssuedBy;
    Instant certBussinessRegistryIssuedDate;

    @Schema(description = "Thông tin số lượng nhập khẩu")
    QuantityDetailInfoDto importInfo = new QuantityDetailInfoDto();

    @Schema(description = "Thông tin số lượng xuất khẩu")
    QuantityDetailInfoDto exportInfo = new QuantityDetailInfoDto();

    @Schema(description = "Tông tin số lượng tổng (cả nhập và xuất khẩu)")
    QuantityDetailInfoDto totalInfo = new QuantityDetailInfoDto();
}
