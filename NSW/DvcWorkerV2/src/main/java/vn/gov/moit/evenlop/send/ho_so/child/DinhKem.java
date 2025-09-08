package vn.gov.moit.evenlop.send.ho_so.child;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "DinhKem")
@XmlAccessorType(XmlAccessType.FIELD)
public class DinhKem {

    @XmlElement(name = "ma")
    private String ma;

    @NotBlank(message = "Tên file là bắt buộc")
    @Size(max = 200, message = "Tên file không được quá 200 ký tự")
    @XmlElement(name = "ten")
    private String ten;

    @NotBlank(message = "Url tệp đính kèm là bắt buộc")
    @Size(max = 200, message = "Url tệp đính kèm không được quá 200 ký tự")
    @XmlElement(name = "url")
    private String url;

    public DinhKem() {
    }

    public DinhKem(String ma, String ten, String url) {
        this.ma = ma;
        this.ten = ten;
        this.url = url;
    }

    public String getMa() {
        return ma;
    }

    public void setMa(String ma) {
        this.ma = ma;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getTen() {
        return ten;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }
}
