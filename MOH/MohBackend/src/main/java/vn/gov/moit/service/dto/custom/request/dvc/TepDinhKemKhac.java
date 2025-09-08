package vn.gov.moit.service.dto.custom.request.dvc;

import lombok.*;
import lombok.experimental.FieldNameConstants;

@Getter
@Setter
@ToString
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
@FieldNameConstants
public class TepDinhKemKhac {

    private String tenGiayTo;
    private String soLuong;
    /**
     * - 1: Giấy tờ thu khi tiếp nhận hồ sơ;
     * - 2: Giấy tờ thu khi bổ sung hồ sơ;
     * - 4: Giấy tờ thu khi trả kết quả
     */
    private String loaiGiayTo;
}
