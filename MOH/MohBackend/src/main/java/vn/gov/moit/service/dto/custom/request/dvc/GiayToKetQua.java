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
public class GiayToKetQua {

    private String tenGiayTo;
    private String duongDanTepTinKetQua;

    /**
     * LayDanhMucKetQua
     */
    private String maGiayToKetQua;

    private String maThanhPhanHoSo;
    private String giayToId;
}
