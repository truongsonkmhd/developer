package vn.gov.moit.service.dto.custom.response.statistic;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DrugPrecursorDetailStatisticResponseDto {

    UUID id;

    String casCode;

    String hsCode;

    String hsCodeMix;

    String vietNameseName;

    String englishName;

    String iupacName;

    String traceName;

    String formulaChemical;

    // thông tin thống kê doanh nghiệp xuất/nhập khẩu
    List<CompanyInfoStatisticResponseDto> companyInfoList = new ArrayList<>();
}
