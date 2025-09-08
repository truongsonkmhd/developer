package vn.gov.moit.evenlop.send.ho_so;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import vn.gov.moit.evenlop.send.ho_so.child.HoSo;

@XmlRootElement(name = "Body")
@XmlAccessorType(XmlAccessType.FIELD)
public class Body {

    @XmlElement(name = "HoSoXml")
    @JsonProperty("HosoXml")
    private HoSo hoSoXml;

    public HoSo getHoSoXml() {
        return hoSoXml;
    }

    public void setHoSoXml(HoSo hoSoXml) {
        this.hoSoXml = hoSoXml;
    }
}
