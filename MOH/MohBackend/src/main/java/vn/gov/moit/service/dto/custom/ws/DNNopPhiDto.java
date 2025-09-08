package vn.gov.moit.service.dto.custom.ws;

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
public class DNNopPhiDto {

    @Size(max = 2000, message = "không được nhiều hơn 2000 ký tự")
    private String noi_dung_nop_phi;

    @NotNull(message = "ngày thanh toán không được để trống")
    private Instant ngay_thanh_toan;

    @NotNull(message = "đơn vị xử lý không đươc để trống")
    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String don_vi_xu_ly;

    @NotNull(message = "người xử ký không được để trống")
    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String nguoi_xu_ly;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String ma;

    @NotNull(message = "mã giao dịch không được trống")
    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String ma_giao_dich;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String nguoi_nop_tien;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String so_dien_thoai;

    @NotNull(message = "số tiền không được trống")
    private Double so_tien;

    @NotNull(message = "tên lệ phí không được trống")
    private String ten_le_phi;

    private TepTinDto tep_tin;
}
