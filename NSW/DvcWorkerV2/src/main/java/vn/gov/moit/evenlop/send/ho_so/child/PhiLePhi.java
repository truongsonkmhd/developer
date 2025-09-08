package vn.gov.moit.evenlop.send.ho_so.child;


import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "PhiLePhi")
@XmlAccessorType(XmlAccessType.FIELD)
public class PhiLePhi {

    @NotBlank(message = "Mã biểu mẫu lệ phí là bắt buộc")
    @Size(max = 100, message = "Mã biểu mẫu lệ phí không được quá 100 ký tự")
    @XmlElement(name = "ma")
    private String ma;

    @NotBlank(message = "Tên biểu mẫu lệ phí là bắt buộc")
    @Size(max = 200, message = "Tên biểu mẫu lệ phí không được quá 200 ký tự")
    @XmlElement(name = "ten")
    private String ten;

    @NotBlank(message = "Loại lệ phí là bắt buộc")
    @Min(value = 1, message = "Loại hồ sơ phải là 1 hoặc 2")
    @Max(value = 2, message = "Loại hồ sơ phải là 1 hoặc 2")
    @XmlElement(name = "loai")
    private Integer loai;

    @NotBlank(message = "Số tiền là bắt buộc")
    @Size(max = 50, message = "Số tiền không được quá 50 ký tự")
    @XmlElement(name = "sotien")
    @JsonProperty("sotien")
    private String soTien;

    @NotBlank(message = "Thời điểm nộp là bắt buộc")
    @Min(value = 1, message = "Loại hồ sơ phải là 1,2 hoặc 3")
    @Max(value = 3, message = "Loại hồ sơ phải là 1,2 hoặc 3")
    @XmlElement(name = "thoidiem_nop")
    @JsonProperty("thoidiem_nop")
    private Integer thoiDienNop;

    @XmlElement(name = "ghiChu")
    @JsonProperty("ghiChu")
    private String ghiChu;

    public PhiLePhi() {
    }

    public PhiLePhi(String ma, String ten, Integer loai, String soTien, Integer thoiDienNop, String ghiChu) {
        this.ma = ma;
        this.ten = ten;
        this.loai = loai;
        this.soTien = soTien;
        this.thoiDienNop = thoiDienNop;
        this.ghiChu = ghiChu;
    }

    public String getMa() {
        return ma;
    }

    public void setMa(String ma) {
        this.ma = ma;
    }

    public String getTen() {
        return ten;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    public Integer getLoai() {
        return loai;
    }

    public void setLoai(Integer loai) {
        this.loai = loai;
    }

    public String getSoTien() {
        return soTien;
    }

    public void setSoTien(String soTien) {
        this.soTien = soTien;
    }

    public Integer getThoiDienNop() {
        return thoiDienNop;
    }

    public void setThoiDienNop(Integer thoiDienNop) {
        this.thoiDienNop = thoiDienNop;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
}
