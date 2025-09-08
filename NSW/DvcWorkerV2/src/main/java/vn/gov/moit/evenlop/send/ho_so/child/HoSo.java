package vn.gov.moit.evenlop.send.ho_so.child;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.util.List;

@XmlRootElement(name = "HoSoXml")
@XmlAccessorType(XmlAccessType.FIELD)
public class HoSo {

    @XmlElement(name = "Header")
    @JsonProperty("Header")
    private HeaderHoSo header;

    @XmlElement(name = "ChuHoSo")
    @JsonProperty("ChuHoSo")
    private ChuHoSo chuHoSo;

    @XmlElement(name = "GiayToDinhKems")
    @JsonProperty("GiayToDinhKems")
    private List<GiayToDinhKem> giayToDinhKems;

    @XmlElement(name = "PhiLePhis")
    @JsonProperty("PhiLePhis")
    private List<PhiLePhi> phiLePhis;

    @XmlElement(name = "NguoiNhanKetQua")
    @JsonProperty("NguoiNhanKetQua")
    private NguoiNhanKetQua nguoiNhanKetQua;

    public HoSo(HeaderHoSo header, ChuHoSo chuHoSo, List<GiayToDinhKem> giayToDinhKems, List<PhiLePhi> phiLePhis, NguoiNhanKetQua nguoiNhanKetQua) {
        this.header = header;
        this.chuHoSo = chuHoSo;
        this.giayToDinhKems = giayToDinhKems;
        this.phiLePhis = phiLePhis;
        this.nguoiNhanKetQua = nguoiNhanKetQua;
    }

    public HoSo() {
    }

    public NguoiNhanKetQua getNguoiNhanKetQua() {
        return nguoiNhanKetQua;
    }

    public void setNguoiNhanKetQua(NguoiNhanKetQua nguoiNhanKetQua) {
        this.nguoiNhanKetQua = nguoiNhanKetQua;
    }

    public List<PhiLePhi> getPhiLePhis() {
        return phiLePhis;
    }

    public void setPhiLePhis(List<PhiLePhi> phiLePhis) {
        this.phiLePhis = phiLePhis;
    }

    public List<GiayToDinhKem> getGiayToDinhKems() {
        return giayToDinhKems;
    }

    public void setGiayToDinhKems(List<GiayToDinhKem> giayToDinhKems) {
        this.giayToDinhKems = giayToDinhKems;
    }

    public ChuHoSo getChuHoSo() {
        return chuHoSo;
    }

    public void setChuHoSo(ChuHoSo chuHoSo) {
        this.chuHoSo = chuHoSo;
    }

    public HeaderHoSo getHeader() {
        return header;
    }

    public void setHeader(HeaderHoSo header) {
        this.header = header;
    }

}
