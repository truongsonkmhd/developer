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
public class KetNoiCSDL {

    /**
     * 1: CSDLQG về Dân cư
     * 2: CSDLQG về đăng ký doanh nghiệp
     * 3: CSDLQG về đất đai quốc gia
     * 4: CSDLQG về tài chính
     * 5: CSDLQG về bảo hiểm
     * 6: CSDLQG về thống kê, tổng hợp dân số
     * 7: Các cơ sở DL chuyên ngành khác của BNĐP
     */
    private String maCSDL;
}
