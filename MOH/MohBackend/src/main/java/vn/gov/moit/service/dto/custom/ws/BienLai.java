package vn.gov.moit.service.dto.custom.ws;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BienLai {

    @NotNull(message = "Số biên lai không được để trống")
    private String so;

    @NotNull(message = "Tên lệ phí không được để trống")
    private String ten_le_phi;

    @NotNull(message = "Mã hồ sơ không được để trống")
    private String ma_ho_so;

    @NotNull(message = "Tên doanh nghiệp không được để trống")
    private String ten_doanh_nghiep;

    @NotNull(message = "Mã số thuế không được để trống")
    private String ma_so_thue;

    @NotNull(message = "Địa chỉ doanh nghiệp không được để trống")
    private String dia_chi;

    @NotNull(message = "Số tiền không được để trống")
    private Double so_tien;

    @NotNull(message = "Hình thức thanh toán không được để trống")
    private String hinh_thuc_thanh_toan;

    @NotNull(message = "Tên người thu tền")
    private String ten_nguoi_thu_tien;

    private TepTinDto anh_chu_ky;

    @NotNull(message = "ngày ký không được để trống")
    private Instant ngay_ky;


}
