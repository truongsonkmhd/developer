package vn.gov.moit.service.dto.custom.ws;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChiTieuChatLuongDto {
    private Integer stt;
    private String ten;
    private String don_vi_tinh;
    private String muc_cong_bo;
}
