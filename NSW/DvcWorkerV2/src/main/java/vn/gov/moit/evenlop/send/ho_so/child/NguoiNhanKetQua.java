package vn.gov.moit.evenlop.send.ho_so.child;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "NguoiNhanKetQua")
@XmlAccessorType(XmlAccessType.FIELD)
public class NguoiNhanKetQua {

    @XmlElement(name = "noinhan")
    @JsonProperty("noinhan")
    private String noiNhan;
    @XmlElement(name = "hovaten")
    @JsonProperty("hovaten")
    private String hoVaTen;
    @XmlElement(name = "diachi")
    @JsonProperty("diachi")
    private String diaChi;
    @XmlElement(name = "dienthoai")
    @JsonProperty("dienthoai")
    private String dienThoai;
    @XmlElement(name = "mota")
    @JsonProperty("mota")
    private String moTa;

    public NguoiNhanKetQua() {
    }

    public NguoiNhanKetQua(String noiNhan, String hoVaTen, String diaChi, String dienThoai, String moTa) {
        this.noiNhan = noiNhan;
        this.hoVaTen = hoVaTen;
        this.diaChi = diaChi;
        this.dienThoai = dienThoai;
        this.moTa = moTa;
    }

    public String getNoiNhan() {
        return noiNhan;
    }

    public void setNoiNhan(String noiNhan) {
        this.noiNhan = noiNhan;
    }

    public String getHoVaTen() {
        return hoVaTen;
    }

    public void setHoVaTen(String hoVaTen) {
        this.hoVaTen = hoVaTen;
    }

    public String getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }

    public String getDienThoai() {
        return dienThoai;
    }

    public void setDienThoai(String dienThoai) {
        this.dienThoai = dienThoai;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }
}
