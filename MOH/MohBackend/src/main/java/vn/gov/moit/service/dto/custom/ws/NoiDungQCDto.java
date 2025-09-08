package vn.gov.moit.service.dto.custom.ws;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NoiDungQCDto {

    @Size(max = 13, message = "không được vượt quá 13 ký tự")
    private String stt;

    @Size(max = 250, message = "không được vượt quá 250 ký tự")
    private String ten_sanpham;

    @Size(max = 250, message = "không được vượt quá 250 ký tự")
    private String so_ky_hieu;

    private Instant ngay_tiep_nhan;

}
