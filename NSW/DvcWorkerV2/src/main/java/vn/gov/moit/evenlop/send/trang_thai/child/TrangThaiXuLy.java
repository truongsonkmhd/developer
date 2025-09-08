package vn.gov.moit.evenlop.send.trang_thai.child;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import vn.gov.moit.ws.annotations.CustomJsonDateDeserializer;
import vn.gov.moit.ws.annotations.DateSerialization;

import java.util.Date;
import java.util.List;

@XmlRootElement(name = "TrangThaiXuLy")
@XmlAccessorType(XmlAccessType.FIELD)
public class TrangThaiXuLy {

    @Size(max = 400, message = "Ghi chú trạng thái xử lý không được quá 400 ký tự")
    @XmlElement(name = "ghichu")
    @JsonProperty("ghichu")
    private String ghiChu;

    @NotBlank(message = "Họ và tên là bắt buộc")
    @Size(max = 100, message = "Họ tên trạng thái xử lý không được quá 100 ký tự")
    @XmlElement(name = "hovaten")
    @JsonProperty("hovaten")
    private String hoVaTen;

    @NotBlank(message = "Thời gian trạng thái xử lý là bắt buộc")
    @Size(max = 50, message = "Thời gian không được quá 50 ký tự")
    @XmlElement(name = "thoigian")
    @XmlJavaTypeAdapter(DateSerialization.class)
    @JsonProperty("thoigian")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm:ss")
    private Date thoiGian;

    @Size(max = 50, message = "Chúc vụ không được quá 50 ký tự")
    @XmlElement(name = "chucvu")
    @JsonProperty("chucvu")
    private String chucVu;

    @XmlElement(name = "ThanhToan")
    @JsonProperty("ThanhToan")
    private ThanhToan thanhToan;

    @XmlElement(name = "PhiLePhis")
    @JsonProperty("PhiLePhis")
    private List<PhiLePhi> phiLePhis;

    @XmlElement(name = "DinhKems")
    @JsonProperty("DinhKems")
    private List<DinhKem> dinhKems;

    public TrangThaiXuLy() {

    }

    public TrangThaiXuLy(String ghiChu, String hoVaTen, Date thoiGian, String chucVu, ThanhToan thanhToan, List<PhiLePhi> phiLePhis, List<DinhKem> dinhKems) {
        this.ghiChu = ghiChu;
        this.hoVaTen = hoVaTen;
        this.thoiGian = thoiGian;
        this.chucVu = chucVu;
        this.thanhToan = thanhToan;
        this.phiLePhis = phiLePhis;
        this.dinhKems = dinhKems;
    }

    public List<PhiLePhi> getPhiLePhis() {
        return phiLePhis;
    }

    public void setPhiLePhis(List<PhiLePhi> phiLePhis) {
        this.phiLePhis = phiLePhis;
    }

    public List<DinhKem> getDinhKems() {
        return dinhKems;
    }

    public void setDinhKems(List<DinhKem> dinhKems) {
        this.dinhKems = dinhKems;
    }

    public ThanhToan getThanhToan() {
        return thanhToan;
    }

    public void setThanhToan(ThanhToan thanhToan) {
        this.thanhToan = thanhToan;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public String getHoVaTen() {
        return hoVaTen;
    }

    public void setHoVaTen(String hoVaTen) {
        this.hoVaTen = hoVaTen;
    }

    public Date getThoiGian() {
        return thoiGian;
    }

    public void setThoiGian(Date thoiGian) {
        this.thoiGian = thoiGian;
    }

    public String getChucVu() {
        return chucVu;
    }

    public void setChucVu(String chucVu) {
        this.chucVu = chucVu;
    }
}
