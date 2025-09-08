package vn.gov.moit.service.dto.custom.request.dvc;

import lombok.*;
import lombok.experimental.FieldNameConstants;
import org.apache.poi.hpsf.Decimal;

@Getter
@Setter
@ToString
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
@FieldNameConstants
public class LePhi {

    private String tenPhiLePhi;
    private String maPhiLePhi;
    /**
     * - 1: Lệ phí thu khi tiếp nhận hồ sơ;
     * - 2: Lệ phí thu khi bổ sung hồ sơ;
     * - 4: Lệ phí thu khi trả kết quả.
     */
    private String hinhThucThu;
    private Decimal gia;
    /**
     * LayDanhMucLePhi
     */
    private String loaiPhiLePhi;
}
