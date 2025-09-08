package vn.gov.moit.service.dto.custom.response.statistic;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DrugPrecursorStatisticResponseDto {

    UUID id;

//    Integer stt;

    String casCode;

    String hsCode;

    String hsCodeMix;

    String vietNameseName;

    String englishName;

    String iupacName;

    String traceName;

    String formulaChemical;

    @Schema(description = "Thông tin số lượng nhập khẩu")
    QuantityDetailInfoDto importInfo = new QuantityDetailInfoDto();

    @Schema(description = "Thông tin số lượng xuất khẩu")
    QuantityDetailInfoDto exportInfo = new QuantityDetailInfoDto();

    @Schema(description = "Tông tin số lượng tổng (cả nhập và xuất khẩu)")
    QuantityDetailInfoDto totalInfo = new QuantityDetailInfoDto();
}


