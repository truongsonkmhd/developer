package vn.gov.moit.service.dto.custom.response;

import lombok.*;
import lombok.experimental.FieldDefaults;
import vn.gov.moit.domain.enumeration.HinhThucHoSoEnum;
import vn.gov.moit.domain.enumeration.LoaiHoSoEnum;
import vn.gov.moit.service.dto.UserDTO;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConcurrentDocumentDto {
    UUID id;
    String nswCode;
    HinhThucHoSoEnum hinhThuc;
    LoaiHoSoEnum loaiHoSo;
    String purpose;
    Instant processDeadlineTime;
    String stepStatusName;
    UserDTO defaultUser;
    List<UserDTO> usersInNextStep;

    // thêm thông tin cho TH xuất công văn gửi C04(BCA)
    String provinceName;
    Instant receiveTime;
    String companyName;
    String taxCode;
    String address;
}
