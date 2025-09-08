package vn.gov.moit.evenlop.send.trang_thai.child;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "NguoiNop")
@XmlAccessorType(XmlAccessType.FIELD)
public class NguoiNop {

    @NotBlank(message = "Họ và tên người nộp là bắt buộc")
    @Size(max = 50, message = "Họ và tên người nộp không được quá 50 ký tự")
    @XmlElement(name = "hovaten")
    @JsonProperty("hovaten")
    private String hoVaTen;

    @NotBlank(message = "Mã định danh người nộp là bắt buộc")
    @Size(max = 50, message = "Mã định danh người nộp không được quá 50 ký tự")
    @XmlElement(name = "madinhdanh")
    @JsonProperty("madinhdanh")
    private String maDinhDanh;

    @NotBlank(message = "Số điện thoại người nộp là bắt buộc")
    @XmlElement(name = "dienthoai")
    @JsonProperty("dienthoai")
    private String dienThoai;

    @XmlElement(name = "diachi")
    @JsonProperty("diachi")
    private String diaChi;

    public NguoiNop() {
    }

    public NguoiNop(String hoVaTen, String maDinhDanh, String dienThoai, String diaChi) {
        this.hoVaTen = hoVaTen;
        this.maDinhDanh = maDinhDanh;
        this.dienThoai = dienThoai;
        this.diaChi = diaChi;
    }

    public String getHoVaTen() {
        return hoVaTen;
    }

    public void setHoVaTen(String hoVaTen) {
        this.hoVaTen = hoVaTen;
    }

    public String getMaDinhDanh() {
        return maDinhDanh;
    }

    public void setMaDinhDanh(String maDinhDanh) {
        this.maDinhDanh = maDinhDanh;
    }

    public String getDienThoai() {
        return dienThoai;
    }

    public void setDienThoai(String dienThoai) {
        this.dienThoai = dienThoai;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }
}
