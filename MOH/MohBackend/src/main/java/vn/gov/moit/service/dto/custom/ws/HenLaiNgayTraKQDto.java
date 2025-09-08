package vn.gov.moit.service.dto.custom.ws;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotEmpty;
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
public class HenLaiNgayTraKQDto {

    @NotNull(message = "ngày xử lý không được để trống")
    private Instant ngay_xu_ly;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String don_vi_xu_ly;

    private Instant thoigian_hentra_kq;

    @Size(max = 250, message = "không được quá 250 ký tự")
    private String ly_do;

    private List<TepTinDto> ds_teptin;
}
