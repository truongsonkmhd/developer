package vn.gov.moit.service.dto.custom.ws;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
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
public class ThongBaoKQDto {
    @NotNull(message = "ngày xử lý không được trống")
    private Instant ngay_xu_ly;

    @NotNull(message = "đơn vị xử lý không được trống")
    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String don_vi_xu_ly;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String noi_dung;

    private List<TepTinDto> ds_teptin;
}
