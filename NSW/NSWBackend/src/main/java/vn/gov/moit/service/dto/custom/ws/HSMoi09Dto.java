package vn.gov.moit.service.dto.custom.ws;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HSMoi09Dto {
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

    @NotNull(message = "số giấy chứng nhận cơ sở an toàn thực phẩm không được để trống")
    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String so_gcncs_attp;

    @NotNull(message = "ngày cấp không được để trống")
    private Instant ngay_cap;

    @NotNull(message = "nơi cấp không được để trống")
    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String noi_cap;

    @NotNull(message = "tên sản phẩm không được để trống")
    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String ten_san_pham;

    @NotNull(message = "thành phần không được để trống")
    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String thanh_phan;

    @NotNull(message = "chỉ tiêu chất lượng không được để trống")
    private List<ChiTieuChatLuongDto> ds_chi_tieu_chat_luong = new ArrayList<>();

    @NotNull(message = "thời gian sử dụng không được để trống")
    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String thoi_gian_su_dung;

    @NotNull(message = "quy cách đóng gói không được để trống")
    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String quy_cach_dong_goi;

    @NotNull(message = "tên địa chỉ cơ sở sản xuất không được để trống")
    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String ten_dia_chi_co_so_sx;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String quy_chuan_ky_thuat;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String thong_tu_bo_nganh;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String quy_chuan_ky_thuat_dp;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String tieu_chuan_quoc_gia;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String tieu_chuan_quoc_te;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String tieu_chuan_san_xuat;

    private List<TepTinDto> ds_teptin;

    private List<MauNhanSPDto> ds_nhan_sp;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String ten_nguoi_ky;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String chuc_danh;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String dia_diem_ky;

    @NotNull(message = "ngày ký không được để trống")
    private Instant ngay_ky;

    @Size(max = 50, message = "không được nhiều hơn 50 ký tự")
    private String ma_tinh_thanhpho_co_so_sx;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String tinh_thanhpho_co_so_sx;

    @Size(max = 50, message = "không được nhiều hơn 50 ký tự")
    private String ma_phuong_xa_co_so_sx;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String phuong_xa_co_so_sx;

    @Size(max = 250, message = "không được nhiều hơn 250 ký tự")
    private String so_dang_ky;

}
