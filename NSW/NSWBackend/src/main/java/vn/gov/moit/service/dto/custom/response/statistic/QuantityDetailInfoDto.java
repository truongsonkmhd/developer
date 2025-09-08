package vn.gov.moit.service.dto.custom.response.statistic;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class QuantityDetailInfoDto {


    @Schema(description = "Số lượng theo LRT")
    Double quantity_KGM = 0D;
    @Schema(description = "Tên đơn vị tính theo LRT")
    String quantityUnitName_KGM;
    @Schema(description = "Mã đơn vị tính theo LRT")
    String quantityUnitCode_KGM;


    @Schema(description = "Số lượng theo LTR")
    Double quantity_LTR= 0D;
    @Schema(description = "Tên đơn vị tính theo LTR")
    String quantityUnitName_LTR;
    @Schema(description = "Mã đơn vị tính theo LTR")
    String quantityUnitCode_LTR;
}
