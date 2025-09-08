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
public class YCNopPhiDto {

    @Size(max = 2000, message = "không được nhiều hơn 2000 ký tự")
    private String noi_dung;

    @NotNull(message = "ngày xử ký không được để trống")
    private Instant ngay_xu_ly;

    @NotNull(message = "người xử lý không được để trống")
    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String nguoi_xu_ly;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String so_tai_khoan;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String chu_tai_khoan;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String ngan_hang;

    private String noi_dung_qr;

    private List<LePhiDto> ds_le_phi;

}
