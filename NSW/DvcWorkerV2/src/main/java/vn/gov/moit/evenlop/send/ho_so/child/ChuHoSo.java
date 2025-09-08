package vn.gov.moit.evenlop.send.ho_so.child;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "ChuHoSo")
@XmlAccessorType(XmlAccessType.FIELD)
public class ChuHoSo {
    @NotBlank(message = "Loại Chủ hồ sơ là bắt buộc")
    @Pattern(regexp = "^(dn|tc|cd)$", message = "Loại Chủ hồ sơ phải là 'dn', 'tc', hoặc 'cd'")
    @XmlElement(name = "loai")
    @JsonProperty("loai")
    private String loai;

    @NotBlank(message = "Tên Chủ hồ sơ là bắt buộc")
    @Size(max = 50, message = "Tên Chủ hồ sơ không được quá 50 ký tự")
    @XmlElement(name = "ten")
    private String ten;

    @NotBlank(message = "Mã định danh Chủ hồ sơ là bắt buộc")
    @Pattern(regexp = "^(Doanh nghiệp|Tổ chức|Công Dân)$", message = "Loại Chủ hồ sơ phải là 'dn', 'tc', hoặc 'cd'")
    @XmlElement(name = "madinhdanh")
    @JsonProperty("madinhdanh")
    private String maDinhDanh;

    @XmlElement(name = "DiaChi")
    @JsonProperty("DiaChi")
    private DiaChi diaChi;

    @Size(max = 20, message = "Điện thoại Chủ hồ sơ không được quá 20 ký tự")
    @XmlElement(name = "dienthoai")
    @JsonProperty("dienthoai")
    private String dienThoai;

    @Size(max = 50, message = "fax Chủ hồ sơ không được quá 50 ký tự")
    @XmlElement(name = "fax")
    private String fax;

    @Size(max = 50, message = "website Chủ hồ sơ không được quá 50 ký tự")
    @XmlElement(name = "website")
    private String website;

    @Size(max = 50, message = "email Chủ hồ sơ không được quá 50 ký tự")
    @XmlElement(name = "email")
    private String email;

    @XmlElement(name = "NguoiNop")
    @JsonProperty("NguoiNop")
    private NguoiNop nguoiNop;

    public ChuHoSo() {
    }

    public ChuHoSo(String loai, String ten, String maDinhDanh, DiaChi diaChi, String dienThoai, String fax, String website, String email, NguoiNop nguoiNop) {
        this.loai = loai;
        this.ten = ten;
        this.maDinhDanh = maDinhDanh;
        this.diaChi = diaChi;
        this.dienThoai = dienThoai;
        this.fax = fax;
        this.website = website;
        this.email = email;
        this.nguoiNop = nguoiNop;
    }

    public String getLoai() {
        return loai;
    }

    public void setLoai(String loai) {
        this.loai = loai;
    }

    public String getTen() {
        return ten;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    public String getMaDinhDanh() {
        return maDinhDanh;
    }

    public void setMaDinhDanh(String maDinhDanh) {
        this.maDinhDanh = maDinhDanh;
    }

    public DiaChi getDiaChi() {
        return diaChi;
    }

    public void setDiaChi(DiaChi diaChi) {
        this.diaChi = diaChi;
    }


    public String getDienThoai() {
        return dienThoai;
    }

    public void setDienThoai(String dienThoai) {
        this.dienThoai = dienThoai;
    }

    public String getFax() {
        return fax;
    }

    public void setFax(String fax) {
        this.fax = fax;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public NguoiNop getNguoiNop() {
        return nguoiNop;
    }

    public void setNguoiNop(NguoiNop nguoiNop) {
        this.nguoiNop = nguoiNop;
    }
}
