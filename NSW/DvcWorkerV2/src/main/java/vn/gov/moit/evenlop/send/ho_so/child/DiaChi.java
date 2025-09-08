package vn.gov.moit.evenlop.send.ho_so.child;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Size;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "DiaChi")
@XmlAccessorType(XmlAccessType.FIELD)
public class DiaChi {

    @Size(max = 50, message = "Mã tỉnh không được quá 50 ký tự")
    @XmlElement(name = "tinh_ma")
    @JsonProperty("tinh_ma")
    private String tinhMa;

    @Size(max = 255, message = "Tên tỉnh người nộp không được quá 255 ký tự")
    @XmlElement(name = "tinh_ten")
    @JsonProperty("tinh_ten")
    private String tinhTen;

    @Size(max = 50, message = "Mã huyện không được quá 50 ký tự")
    @XmlElement(name = "huyen_ma")
    @JsonProperty("huyen_ma")
    private String huyenMa;

    @Size(max = 255, message = "Tên huyện không được quá 255 ký tự")
    @XmlElement(name = "huyen_ten")
    @JsonProperty("huyen_ten")
    private String huyenTen;

    @Size(max = 50, message = "Mã xã không được quá 50 ký tự")
    @XmlElement(name = "xa_ma")
    @JsonProperty("xa_ma")
    private String xaMa;

    @Size(max = 255, message = "Tên xã người nộp không được quá 255 ký tự")
    @XmlElement(name = "xa_ten")
    @JsonProperty("xa_ten")
    private String xaTen;

    @Size(max = 1000, message = "Chi tiết không được quá 100 ký tự")
    @XmlElement(name = "chitiet")
    @JsonProperty("chitiet")
    private String chiTiet;

    public DiaChi() {
    }

    public DiaChi(String tinhMa, String tinhTen, String huyenMa, String huyenTen, String xaMa, String xaTen, String chiTiet) {
        this.tinhMa = tinhMa;
        this.tinhTen = tinhTen;
        this.huyenMa = huyenMa;
        this.huyenTen = huyenTen;
        this.xaMa = xaMa;
        this.xaTen = xaTen;
        this.chiTiet = chiTiet;
    }

    public String getTinhMa() {
        return tinhMa;
    }

    public void setTinhMa(String tinhMa) {
        this.tinhMa = tinhMa;
    }

    public String getTinhTen() {
        return tinhTen;
    }

    public void setTinhTen(String tinhTen) {
        this.tinhTen = tinhTen;
    }

    public String getHuyenMa() {
        return huyenMa;
    }

    public void setHuyenMa(String huyenMa) {
        this.huyenMa = huyenMa;
    }

    public String getHuyenTen() {
        return huyenTen;
    }

    public void setHuyenTen(String huyenTen) {
        this.huyenTen = huyenTen;
    }

    public String getXaMa() {
        return xaMa;
    }

    public void setXaMa(String xaMa) {
        this.xaMa = xaMa;
    }

    public String getXaTen() {
        return xaTen;
    }

    public void setXaTen(String xaTen) {
        this.xaTen = xaTen;
    }

    public String getChiTiet() {
        return chiTiet;
    }

    public void setChiTiet(String chiTiet) {
        this.chiTiet = chiTiet;
    }
}
