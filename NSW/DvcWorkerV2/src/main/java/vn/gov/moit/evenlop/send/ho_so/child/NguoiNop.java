package vn.gov.moit.evenlop.send.ho_so.child;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import vn.gov.moit.ws.annotations.CustomJsonDateDeserializer;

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

    @Size(max = 50, message = "Ngày sinh người nộp không được quá 50 ký tự")
    @XmlJavaTypeAdapter(CustomJsonDateDeserializer.class)
    @XmlElement(name = "ngaysinh")
    @JsonProperty("ngaysinh")
    private String ngaySinh;

    @Size(max = 20, message = "Điện thoại người nộp không được quá 20 ký tự")
    @XmlElement(name = "dienthoai")
    @JsonProperty("dienthoai")
    private String dienThoai;

    @Size(max = 50, message = "Email người nộp không được quá 50 ký tự")
    @XmlElement(name = "email")
    private String email;

    @Size(max = 1000, message = "Địa chỉ người nộp không được quá 100 ký tự")
    @XmlElement(name = "diachi")
    @JsonProperty("diachi")
    private String diaChi;

    public NguoiNop() {
    }

    public NguoiNop(String hoVaTen, String maDinhDanh, String ngaySinh, String dienThoai, String email, String diaChi) {
        this.hoVaTen = hoVaTen;
        this.maDinhDanh = maDinhDanh;
        this.ngaySinh = ngaySinh;
        this.dienThoai = dienThoai;
        this.email = email;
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

    public String getNgaySinh() {
        return ngaySinh;
    }

    public void setNgaySinh(String ngaySinh) {
        this.ngaySinh = ngaySinh;
    }

    public String getDienThoai() {
        return dienThoai;
    }

    public void setDienThoai(String dienThoai) {
        this.dienThoai = dienThoai;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }
}
