package vn.gov.moit.service.dto.custom.ws;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class YCKhacPhucDto {
    @Size(max = 2000, message = "không được vượt quá 2000 ký tự")
    private String noi_dung;

    @NotNull(message = "ngày yêu cầu không được để trống")
    private Instant ngay_yeu_cau;

    @NotNull(message = "đơn vị xử lý không được để trống")
    @Size(max = 250, message = "không được vượt quá 250 ký tự")
    private String don_vi_xu_ly;

    @NotNull(message = "người xử lý không được để trống")
    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String nguoi_xu_ly;

    private List<TepTinDto> ds_teptin;

}
