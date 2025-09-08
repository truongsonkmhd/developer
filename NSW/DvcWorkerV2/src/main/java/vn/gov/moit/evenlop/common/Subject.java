package vn.gov.moit.evenlop.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "Subject")
@XmlAccessorType(XmlAccessType.FIELD)
public class Subject {

    @NotBlank(message = "Mã thủ tục là bắt buộc")
    @XmlElement(name = "mathutuc")
    @JsonProperty("mathutuc")
    private String maThuTuc;

    @NotBlank(message = "Mã số hồ sơ là bắt buộc")
    @XmlElement(name = "mahoso")
    @JsonProperty("mahoso")
    private String maHoSo;

    @NotBlank(message = "Mã số biên nhận là bắt buộc")
    @XmlElement(name = "masobiennhan")
    @JsonProperty("masobiennhan")
    private String maSoBienNhan;

    @NotBlank(message = "Mã cơ quan sử lý là bắt buộc")
    @XmlElement(name = "coquanxuly_ma")
    @JsonProperty("coquanxuly_ma")
    private String coQuanXuLyMa;

    @NotBlank(message = "Tên cơ quan xử lý là bắt buộc")
    @XmlElement(name = "coquanxuly_ten")
    @JsonProperty("coquanxuly_ten")
    private String coQuanXuLyTen;

    public Subject() {
    }

    public Subject(String maThuTuc, String maHoSo, String maSoBienNhan, String coQuanXuLyMa, String coQuanXuLyTen) {
        this.maThuTuc = maThuTuc;
        this.maHoSo = maHoSo;
        this.maSoBienNhan = maSoBienNhan;
        this.coQuanXuLyMa = coQuanXuLyMa;
        this.coQuanXuLyTen = coQuanXuLyTen;
    }

    public String getMaThuTuc() {
        return maThuTuc;
    }

    public void setMaThuTuc(String maThuTuc) {
        this.maThuTuc = maThuTuc;
    }

    public String getMaHoSo() {
        return maHoSo;
    }

    public void setMaHoSo(String maHoSo) {
        this.maHoSo = maHoSo;
    }

    public String getMaSoBienNhan() {
        return maSoBienNhan;
    }

    public void setMaSoBienNhan(String maSoBienNhan) {
        this.maSoBienNhan = maSoBienNhan;
    }

    public String getCoQuanXuLyMa() {
        return coQuanXuLyMa;
    }

    public void setCoQuanXuLyMa(String coQuanXuLyMa) {
        this.coQuanXuLyMa = coQuanXuLyMa;
    }

    public String getCoQuanXuLyTen() {
        return coQuanXuLyTen;
    }

    public void setCoQuanXuLyTen(String coQuanXuLyTen) {
        this.coQuanXuLyTen = coQuanXuLyTen;
    }
}
