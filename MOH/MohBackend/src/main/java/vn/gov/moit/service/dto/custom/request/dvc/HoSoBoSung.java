package vn.gov.moit.service.dto.custom.request.dvc;

import java.util.List;
import lombok.*;
import lombok.experimental.FieldNameConstants;

@Getter
@Setter
@ToString
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
@FieldNameConstants
public class HoSoBoSung {

    private String hoSoBoSungId;
    private String nguoiYeuCauBoSung;
    private String noiDungBoSung;
    private String ngayBoSung;
    private String ngayTiepNhanBoSung;
    /**\
     * - True: Công dân đã bổ sung đầy đủ thủ tục hồ sơ;
     * - False: Công dân không bổ sung hồ sơ (quá hạn bổ sung);
     * - Null: Công dân chưa tới bổ sung hồ sơ (còn hạn).
     */
    private String trangThaiBoSung;
    private List<TepDinhKemKhac> danhSachGiayToBoSung;
    private List<LePhi> danhSachLePhiBoSung;
    private String ngayHenTraTruoc;
    private String ngayHenTraMoi;

    private String nguoiTiepNhanBoSung;
    private String thongTinTiepNhan;
}
