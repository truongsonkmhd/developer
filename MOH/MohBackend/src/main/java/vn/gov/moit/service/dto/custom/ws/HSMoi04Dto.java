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
@AllArgsConstructor
@NoArgsConstructor
public class HSMoi04Dto {
    @NotNull(message = "mã số thuế không được để trống")
    @Size(max = 13, message = "không được nhiều hơn 13 ký tự")
    private String ma_so_thue;

    @NotNull(message = "tên doanh nghiệp không được để trống")
    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String ten_dn;

    @NotNull(message = "địa chỉ không được để trống")
    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String dia_chi;

    @NotNull(message = "điện thoại doanh nghiệp không được để trống")
    @Size(max = 50, message = "không được nhiều hơn 50 ký tự")
    private String dien_thoai_dn;

    @Size(max = 50, message = "không được nhiều hơn 50 ký tự")
    private String fax_dn;

    @NotNull(message = "email doanh nghiệp không được để trống")
    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String email_dn;

    @Size(max = 50, message = "không được nhiều hơn 50 ký tự")
    private String ma_tinh_thanhpho;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String tinh_thanhpho;

    @Size(max = 50, message = "không được nhiều hơn 50 ký tự")
    private String ma_phuong_xa;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String phuong_xa;

    //
    @Size(max = 50, message = "không được nhiều hơn 50 ký tự")
    private String ma_tinh_thanhpho_co_so_sx;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String tinh_thanhpho_co_so_sx;

    @Size(max = 50, message = "không được nhiều hơn 50 ký tự")
    private String ma_phuong_xa_co_so_sx;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String phuong_xa_co_so_sx;

    @NotNull(message = "tên địa chỉ cơ sở sản xuất không được để trống")
    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String ten_dia_chi_co_so_sx;

    private List<TepTinDto> ds_teptin;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String ten_nguoi_ky;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String chuc_danh;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String dia_diem_ky;

    private Instant ngay_ky;
}
