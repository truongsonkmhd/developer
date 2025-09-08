package vn.gov.moit.service.dto.custom.response.statistic;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import vn.gov.moit.domain.District;
import vn.gov.moit.domain.Province;
import vn.gov.moit.domain.Ward;
import vn.gov.moit.service.dto.DistrictDTO;
import vn.gov.moit.service.dto.ProvinceDTO;
import vn.gov.moit.service.dto.WardDTO;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CompanyStatisticResponseDto {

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
//    private ProvinceDTO province;
//    private DistrictDTO district;
//    private WardDTO ward;
    Long quantityDocLicensed;   // số lượng hồ sơ đã cấp phép
    Long quantityDocSubmit;     // số lượng hồ sơ đề nghị
}
