package vn.gov.moit.evenlop.send.ho_so.child;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import vn.gov.moit.ws.annotations.CustomJsonDateDeserializer;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.util.Date;


@XmlRootElement(name = "Header")
@XmlAccessorType(XmlAccessType.FIELD)
public class HeaderHoSo {

    @NotBlank(message = "Loại hồ sơ là bắt buộc")
    @Min(value = 0, message = "Loại hồ sơ phải là 0 hoặc 1")
    @Max(value = 1, message = "Loại hồ sơ phải là 0 hoặc 1")
    @XmlElement(name = "loaihoso")
    @JsonProperty("loaihoso")
    private Integer loaiHoSo;
    @XmlElement(name = "sobohoso")
    @JsonProperty("sobohoso")
    private Integer soBoHoSo;
    @XmlElement(name = "songayxuly")
    @JsonProperty("songayxuly")
    private Double soNgayXuLy;

    @XmlJavaTypeAdapter(CustomJsonDateDeserializer.class)
    @XmlElement(name = "ngaytiepnhan")
    @JsonProperty("ngaytiepnhan")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    private Date ngayTiepNhan;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @XmlJavaTypeAdapter(CustomJsonDateDeserializer.class)
    @XmlElement(name = "ngayhentra")
    @JsonProperty("ngayhentra")

    private Date ngayHenTra;

    @XmlElement(name = "trichyeu")
    @JsonProperty("trichyeu")
    private String trinhYeu;

    @XmlElement(name = "ghichu")
    @JsonProperty("ghichu")
    private String ghiChu;

    public HeaderHoSo() {
    }

    public HeaderHoSo(Integer loaiHoSo, Integer soBoHoSo, Double soNgayXuLy, Date ngayTiepNhan, Date ngayHenTra, String trinhYeu, String ghiChu) {
        this.loaiHoSo = loaiHoSo;
        this.soBoHoSo = soBoHoSo;
        this.soNgayXuLy = soNgayXuLy;
        this.ngayTiepNhan = ngayTiepNhan;
        this.ngayHenTra = ngayHenTra;
        this.trinhYeu = trinhYeu;
        this.ghiChu = ghiChu;
    }

    public Integer getLoaiHoSo() {
        return loaiHoSo;
    }

    public void setLoaiHoSo(Integer loaiHoSo) {
        this.loaiHoSo = loaiHoSo;
    }

    public Integer getSoBoHoSo() {
        return soBoHoSo;
    }

    public void setSoBoHoSo(Integer soBoHoSo) {
        this.soBoHoSo = soBoHoSo;
    }

    public Double getSoNgayXuLy() {
        return soNgayXuLy;
    }

    public void setSoNgayXuLy(Double soNgayXuLy) {
        this.soNgayXuLy = soNgayXuLy;
    }

    public Date getNgayTiepNhan() {
        return ngayTiepNhan;
    }

    public void setNgayTiepNhan(Date ngayTiepNhan) {
        this.ngayTiepNhan = ngayTiepNhan;
    }

    public Date getNgayHenTra() {
        return ngayHenTra;
    }

    public void setNgayHenTra(Date ngayHenTra) {
        this.ngayHenTra = ngayHenTra;
    }

    public String getTrinhYeu() {
        return trinhYeu;
    }

    public void setTrinhYeu(String trinhYeu) {
        this.trinhYeu = trinhYeu;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
}
