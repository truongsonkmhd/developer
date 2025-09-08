package vn.gov.moit.evenlop.send.trang_thai.child;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import vn.gov.moit.ws.annotations.DateSerialization;

import java.util.Date;

@XmlRootElement(name = "ThanhToan")
@XmlAccessorType(XmlAccessType.FIELD)
public class ThanhToan {

    @XmlElement(name = "ma")
    private String ma;

    @NotBlank(message = "Loại thanh toán là bắt buộc")
    @Min(value = 0, message = "Loại hồ sơ phải là 0, 1 hoặc 2")
    @Max(value = 2, message = "Loại hồ sơ phải là 0, 1 hoặc 2")
    @XmlElement(name = "loai")
    @JsonProperty("loai")
    private Integer loai;

    @NotBlank(message = "Thời gian thanh toán là bắt buộc")
    @Size(max = 50, message = "Thời gian thanh toán không được quá 50 ký tự")
    @XmlElement(name = "thoigian")
    @XmlJavaTypeAdapter(DateSerialization.class)
    @JsonProperty("thoigian")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm:ss")
    private Date thoiGian;

    @NotBlank(message = "Mã số giao dịch là bắt buộc")
    @Size(max = 50, message = "Mã số giao dịch không được quá 50 ký tự")
    @XmlElement(name = "magiaodich")
    @JsonProperty("magiaodich")
    private String maGiaoDich;

    @NotBlank(message = "Số tiền là bắt buộc")
    @Size(max = 50, message = "Số tiền không được quá 50 ký tự")
    @XmlElement(name = "sotien")
    @JsonProperty("sotien")
    private String soTien;

    @NotBlank(message = "Nội dung của thanh toán là bắt buộc")
    @Size(max = 4000, message = "Mã giao dịch không được quá 4000 ký tự")
    @XmlElement(name = "noidung")
    @JsonProperty("noidung")
    private String noiDung;

    @Size(max = 2000, message = "Phí lệ phí mas không được quá 2000 ký tự")
    @XmlElement(name = "philephi_mas")
    @JsonProperty("philephi_mas")
    private String phiLePhiMas;

    @XmlElement(name = "NguoiNop")
    @JsonProperty("NguoiNop")
    private NguoiNop nguoiNop;

    public ThanhToan() {
    }

    public ThanhToan(String ma, Integer loai, Date thoiGian, String maGiaoDich, String soTien, String noiDung, String phiLePhiMas, NguoiNop nguoiNop) {
        this.ma = ma;
        this.loai = loai;
        this.thoiGian = thoiGian;
        this.maGiaoDich = maGiaoDich;
        this.soTien = soTien;
        this.noiDung = noiDung;
        this.phiLePhiMas = phiLePhiMas;
        this.nguoiNop = nguoiNop;
    }

    public String getMa() {
        return ma;
    }

    public void setMa(String ma) {
        this.ma = ma;
    }

    public Integer getLoai() {
        return loai;
    }

    public void setLoai(Integer loai) {
        this.loai = loai;
    }

    public Date getThoiGian() {
        return thoiGian;
    }

    public void setThoiGian(Date thoiGian) {
        this.thoiGian = thoiGian;
    }

    public String getMaGiaoDich() {
        return maGiaoDich;
    }

    public void setMaGiaoDich(String maGiaoDich) {
        this.maGiaoDich = maGiaoDich;
    }

    public String getSoTien() {
        return soTien;
    }

    public void setSoTien(String soTien) {
        this.soTien = soTien;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public void setNoiDung(String noiDung) {
        this.noiDung = noiDung;
    }

    public String getPhiLePhiMas() {
        return phiLePhiMas;
    }

    public void setPhiLePhiMas(String phiLePhiMas) {
        this.phiLePhiMas = phiLePhiMas;
    }

    public NguoiNop getNguoiNop() {
        return nguoiNop;
    }

    public void setNguoiNop(NguoiNop nguoiNop) {
        this.nguoiNop = nguoiNop;
    }
}
