package vn.gov.moit.evenlop.send.ho_so.child;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.xml.bind.annotation.XmlElement;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.util.List;

@XmlRootElement(name = "GiayToDinhKem")
@XmlAccessorType(XmlAccessType.FIELD)
public class GiayToDinhKem {

    @Size(max = 100, message = "Mã tài liệu đính kèm không được quá 100 ký tự")
    @XmlElement(name = "ma")
    private String ma;

    @NotBlank(message = "Tên giấy tờ đính kièm là bắt buộc")
    @Size(max = 100, message = "Mã định danh người nộp không được quá 100 ký tự")
    @XmlElement(name = "ten")
    private String ten;

    @XmlElement(name = "sobanchinh")
    @JsonProperty("sobanchinh")
    private Integer soBanChinh;

    @XmlElement(name = "sobansao")
    @JsonProperty("sobansao")
    private Integer soBanSao;

    @XmlElement(name = "batbuoc")
    @JsonProperty("batbuoc")
    private Boolean batBuoc;

    @XmlElement(name = "DinhKems")
    @JsonProperty("DinhKems")
    private List<DinhKem> dinhKems;

    public GiayToDinhKem() {
    }

    public GiayToDinhKem(String ma, String ten, Integer soBanChinh, Integer soBanSao, Boolean batBuoc, List<DinhKem> dinhKems) {
        this.ma = ma;
        this.ten = ten;
        this.soBanChinh = soBanChinh;
        this.soBanSao = soBanSao;
        this.batBuoc = batBuoc;
        this.dinhKems = dinhKems;
    }

    public String getMa() {
        return ma;
    }

    public void setMa(String ma) {
        this.ma = ma;
    }

    public String getTen() {
        return ten;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    public Integer getSoBanChinh() {
        return soBanChinh;
    }

    public void setSoBanChinh(Integer soBanChinh) {
        this.soBanChinh = soBanChinh;
    }

    public Integer getSoBanSao() {
        return soBanSao;
    }

    public void setSoBanSao(Integer soBanSao) {
        this.soBanSao = soBanSao;
    }

    public Boolean getBatBuoc() {
        return batBuoc;
    }

    public void setBatBuoc(Boolean batBuoc) {
        this.batBuoc = batBuoc;
    }

    public List<DinhKem> getDinhKems() {
        return dinhKems;
    }

    public void setDinhKems(List<DinhKem> dinhKems) {
        this.dinhKems = dinhKems;
    }
}
