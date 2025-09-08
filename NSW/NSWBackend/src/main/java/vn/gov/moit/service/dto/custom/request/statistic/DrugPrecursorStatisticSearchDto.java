package vn.gov.moit.service.dto.custom.request.statistic;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.FieldDefaults;
import vn.gov.moit.domain.enumeration.HinhThucHoSoEnum;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DrugPrecursorStatisticSearchDto {

    List<UUID> drugPrecursorIds = new ArrayList<>();

    String casCode;

    String hsCode;

    String hsCodeMix;

    String vietNameseName;

    String englishName;

    String iupacName;

    String traceName;

    String formulaChemical;

    @Schema(description = "địa chỉ của doanh nghiệp")
    String address;

    @Schema(description = "mã tỉnh thành địa chỉ trụ sở chính của doanh nghiệp")
    String provinceCode;

    @Schema(description = "mã quận huyện địa chỉ trụ sở chính của doanh nghiệp")
    String districtCode;

    @Schema(description = "mã phường xã địa chỉ trụ sở chính của doanh nghiệp")
    String wardCode;

    String originCountryName;

    String originCountryCode;

    // thông tin đại chỉ

    @Schema(description = "Tìm kiếm hàm lượng từ")
    Double concentrationFrom;

    @Schema(description = "Tìm kiếm hàm lượng đến")
    Double concentrationTo;

    @Schema(description = "Tên Công ty xuất nhập khẩu")
    String contractCompanyName;

    @Schema(description = "Tìm kiếm thời gian bắt đầu cấp phép")
    Instant licenseIssuedDate;
    @Schema(description = "Tìm kiếm thời gian kết thúc cấp phép")
    Instant licenseIssuedDate_End;

    /** hình thức hồ sơ */
    HinhThucHoSoEnum hinhThuc;
}
