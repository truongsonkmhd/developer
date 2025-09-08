package vn.gov.moit.service.dto.custom.request.statistic;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.FieldDefaults;
import vn.gov.moit.domain.enumeration.HinhThucHoSoEnum;
import vn.gov.moit.service.dto.custom.request.search.DistrictSearchDTO;
import vn.gov.moit.service.dto.custom.request.search.ProvinceSearchDto;
import vn.gov.moit.service.dto.custom.request.search.WardSearchDTO;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CompanyInfoStatisticSearchDto {
    private UUID id;

    @Schema(description = "mã số thuế")
    String taxCode;

    @Schema(description = "tên doanh nghiệp")
    String companyName;

    @Schema(description = "địa chỉ")
    String address;

    @Schema(description = "số điện thoại danh nghiệp")
    String companyPhoneNumber;

    @Schema(description = "fax doanh nghiệp")
    String companyFax;

    @Schema(description = "email doanh nghiệp")
    String companyEmail;

    @Schema(description = "mã tỉnh thành địa chỉ trụ sở chính")
    String provinceCode;

    @Schema(description = "tên tỉnh thành địa chỉ trụ sở chính")
    String provinceName;

    @Schema(description = "mã quận huyện địa chỉ trụ sở chính")
    String districtCode;

    @Schema(description = "tên quận huyện địa chỉ trụ sở chính")
    String districtName;

    @Schema(description = "mã phường xã địa chỉ trụ sở chính")
    String wardCode;

    @Schema(description = "tên phưỡng xã địa chỉ trụ sở chính")
    String wardName;

    @Schema(description = "tên người đại diện")
    String representativeName;

    @Schema(description = "tên người liên hệ")
    String contactName;

    @Schema(description = "email người liên hệ")
    String contactEmail;

    @Schema(description = "số điện thoại người liên hệ")
    String contactPhoneNumber;

    @Schema(description = "số giấy chứng nhận đăng ký kinh doanh")
    String certBussinessRegistryNumber;

    @Schema(description = "nơi cấp giấy chứng nhận đăng ký kinh doanh")
    String certBussinessRegistryIssuedBy;

    @Schema(description = "ngày cấp giấy chứng nhận đăng ký kinh doanh")
    Instant certBussinessRegistryIssuedDate;

    @Schema(description = "ngày cấp giấy chứng nhận đăng ký kinh doanh")
    Instant certBussinessRegistryIssuedDate_End;

    ProvinceSearchDto province;

    DistrictSearchDTO district;

    WardSearchDTO ward;

    // thời gian tiếp nhận hồ sơ
    Instant documentReceiveTime;

    // thời gian tiếp nhận hồ sơ
    Instant documentReceiveTime_End;

    @Schema(description = "Hình thức hồ sơ (xuất khẩu/nhập khẩu)")
    HinhThucHoSoEnum hinhThuc;

    @Schema(description = "Tìm kiếm thời gian bắt đầu cấp phép")
    Instant licenseIssuedDate;
    @Schema(description = "Tìm kiếm thời gian kết thúc cấp phép")
    Instant licenseIssuedDate_End;
}
