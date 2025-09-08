package vn.gov.moit.service.dto.custom.ws;


import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
public class TiepNhanDto {

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String noi_dung;

    @NotNull(message = "ngày xử lý không được để trống")
    private Instant ngay_xu_ly;

    @NotNull(message = "đơn vị xử lý không được để trống")
    @Size(max = 250, message = "không được quá 250 ký tự")
    private String don_vi_xu_ly;

    @Min(value = 0, message = "thời gian phải lơn hơn 0")
    private Double thoigian_giaiquyet;

    private Instant thoigian_tra_ketqua;

    private List<TepTinDto> ds_teptin;

    private BienLai bien_lai;

}
