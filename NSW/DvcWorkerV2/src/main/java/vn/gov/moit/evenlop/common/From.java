package vn.gov.moit.evenlop.common;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "From")
@XmlAccessorType(XmlAccessType.FIELD)
public class From {
    @NotBlank(message = "Mã đơn vị gửi là bắt buộc")
    @Size(max = 50, message = "Mã đơn vị gửi không được quá 50 ký tự")
    @XmlElement(name = "code")
    private String code;

    @NotBlank(message = "Tên đơn vị gửi là bắt buộc")
    @Size(max = 50, message = "Tên đơn vị gửi không được quá 50 ký tự")
    @XmlElement(name = "name")
    private String name;

    public From() {
    }

    public From(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
