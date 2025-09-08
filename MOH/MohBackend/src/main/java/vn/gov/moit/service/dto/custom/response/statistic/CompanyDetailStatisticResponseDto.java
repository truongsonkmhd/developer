package vn.gov.moit.service.dto.custom.response.statistic;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CompanyDetailStatisticResponseDto {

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

    // thông tin thống kê tiền chất xuất/nhập khẩu
    List<DrugPrecursorStatisticResponseDto> drugPrecursorList = new ArrayList<>();
}
