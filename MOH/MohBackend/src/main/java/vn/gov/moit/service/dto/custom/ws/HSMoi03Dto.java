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
public class HSMoi03Dto {

    @NotNull(message = "Tên cơ quan không được để trống")
    @Size(max = 250, message = "Không được quá 250 ký tự")
    private String ten_co_quan;

    @NotNull(message = "Tên cơ quan không được để trống")
    @Size(max = 250, message = "Không được quá 250 ký tự")
    private String ma_co_quan;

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

    @Size(max = 50, message = "không được quá 50 ký tự")
    private String so_don_dk;

    private List<NoiDungQCDto> ds_noidung_qc;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String phuongtien_qc;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String hs_baogom;

    private List<TepTinDto> ds_teptin;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String ten_nguoi_ky;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String chuc_danh;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String dia_diem_ky;

    private Instant ngay_ky;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String so_dang_ky;

}
