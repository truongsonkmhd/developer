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
public class TaiLieuNop {

    private String tenTepDinhKem;
    private String maThanhPhanHoSo;
    private String duongDanTaiTepTin;

    /**
     * 0: không phải file được số hóa không phải file được số hóa
     * 1: là file được số hóa
     */
    private String duocSoHoa;
    /**
     * 0: không phải tái sử dụng
     * 1: tái sử dụng từ thành phần hồ sơ khác
     * 2: tái sử dụng từ kết quả xử lý hồ sơ khác
     */
    private String duocTaiSuDung;
    /**
     * 0: không lấy
     * 1: có lấy
     */
    private String duocLayTuKhoDMQG;

    private String tepDinhKemId;
    private String isDeleted;
    private String maKetQuaThayThe;
}
