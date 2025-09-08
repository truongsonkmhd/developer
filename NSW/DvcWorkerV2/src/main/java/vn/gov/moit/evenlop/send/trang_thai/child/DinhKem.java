package vn.gov.moit.evenlop.send.trang_thai.child;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "DinhKem")
@XmlAccessorType(XmlAccessType.FIELD)
public class DinhKem {

    @NotBlank(message = "Tên file là bắt buộc")
    @Size(max = 200, message = "Tên file không được quá 200 ký tự")
    @XmlElement(name = "ten")
    @JsonProperty("ten")
    private String ten;

    @NotBlank(message = "Định dạng file là bắt buộc")
    @Size(max = 10, message = "Định dạng file không được quá 10 ký tự")
    @XmlElement(name = "dinhdang")
    @JsonProperty("dinhdang")
    private String dinhDang;

    @NotBlank(message = "Url tệp đính kèm là bắt buộc")
    @Size(max = 100, message = "Url tệp đính kèm không được quá 100 ký tự")
    @XmlElement(name = "url")
    @JsonProperty("url")
    private String url;

    public DinhKem() {
    }

    public DinhKem(String ten, String dinhDang, String url) {
        this.ten = ten;
        this.dinhDang = dinhDang;
        this.url = url;
    }

    public String getTen() {
        return ten;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    public String getDinhDang() {
        return dinhDang;
    }

    public void setDinhDang(String dinhDang) {
        this.dinhDang = dinhDang;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}

