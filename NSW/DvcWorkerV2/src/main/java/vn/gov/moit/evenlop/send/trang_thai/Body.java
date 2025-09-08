package vn.gov.moit.evenlop.send.trang_thai;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import vn.gov.moit.evenlop.send.trang_thai.child.TrangThaiXuLy;

@XmlRootElement(name = "Body")
@XmlAccessorType(XmlAccessType.FIELD)
public class Body {

    @XmlElement(name = "TrangThaiXuLy")
    private TrangThaiXuLy trangThaiXuLy;

    public TrangThaiXuLy getTrangThaiXuLy() {
        return trangThaiXuLy;
    }

    public void setTrangThaiXuLy(TrangThaiXuLy trangThaiXuLy) {
        this.trangThaiXuLy = trangThaiXuLy;
    }
}
