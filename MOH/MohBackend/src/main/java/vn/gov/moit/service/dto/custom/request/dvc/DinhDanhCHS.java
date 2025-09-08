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
public class DinhDanhCHS {

    /**
     * 1: Căn cước công dân
     * 2: Chứng minh nhân dân
     * 3: Mã số thuế DN
     * 4: Số hộ chiếu
     * 5: Số CMND quân đội
     */
    private String loaiDinhDanh; // 3: Mã số thuế DN

    private String soDinhDanh; // mã số thuế
}
