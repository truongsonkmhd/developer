package vn.gov.moit.service.dto.custom.response.auth;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import vn.gov.moit.security.AuthoritiesConstants;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserBytResponse {
    private String username;

    // thông tin tài khoản
    private Integer loaidoituong;
    private String ten;
    private Integer loaihinh;
    private String ten_quocte;
    private String quyetdinhthanhlap;
    private String ngaysinh;
    private String quoctich;
    private Integer gioitinh;
    private String madinhdanh;
    private Integer loai;
    private String ngaycap;
    private String noicap;
    private String email;
    private String dienthoai;
    private String fax;

    // địa chỉ
    private String tinh_ma;
    private String tinh_ten;
    private String huyen_ma;
    private String huyen_ten;
    private String xa_ma;
    private String xa_ten;

    // Người đại diện
    private String ndd_ten;
    private String ndd_chucdanh;
    private String ndd_madinhdanh;
    private String  ndd_ngaycap;
    private String ndd_noicap;
    private String ndd_dienthoai;

    private Set<String> roles = Set.of(AuthoritiesConstants.NORMAL_USER);

}
