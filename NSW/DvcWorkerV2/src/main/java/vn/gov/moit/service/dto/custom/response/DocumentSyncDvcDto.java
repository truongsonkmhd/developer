package vn.gov.moit.service.dto.custom.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

public class DocumentSyncDvcDto {
    private String nswCode;

    private String documentTypeCode;

    private String documentTypeName;

    private Instant receiveTime;

    private String companyEmail;

    private String companyFax;

    private String companyPhoneNumber;

    private Instant processDeadlineTime;

    private Instant completedTime;

    private String companyName;

    private String companyCode;

    // new
    private String wardCode;

    private String wardName;

    private String provinceCode;

    private String provinceName;

    private String address;

    private String loaiThuTuc;

    public String getLoaiThuTuc() {
        return loaiThuTuc;
    }

    public void setLoaiThuTuc(String loaiThuTuc) {
        this.loaiThuTuc = loaiThuTuc;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getWardCode() {
        return wardCode;
    }

    public void setWardCode(String wardCode) {
        this.wardCode = wardCode;
    }

    public String getWardName() {
        return wardName;
    }

    public void setWardName(String wardName) {
        this.wardName = wardName;
    }

    public String getProvinceCode() {
        return provinceCode;
    }

    public void setProvinceCode(String provinceCode) {
        this.provinceCode = provinceCode;
    }

    public String getProvinceName() {
        return provinceName;
    }

    public void setProvinceName(String provinceName) {
        this.provinceName = provinceName;
    }

    public String getNswCode() {
        return nswCode;
    }

    public void setNswCode(String nswCode) {
        this.nswCode = nswCode;
    }

    public String getCompanyCode() {
        return companyCode;
    }

    public void setCompanyCode(String companyCode) {
        this.companyCode = companyCode;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public Instant getCompletedTime() {
        return completedTime;
    }

    public void setCompletedTime(Instant completedTime) {
        this.completedTime = completedTime;
    }

    public Instant getProcessDeadlineTime() {
        return processDeadlineTime;
    }

    public void setProcessDeadlineTime(Instant processDeadlineTime) {
        this.processDeadlineTime = processDeadlineTime;
    }

    public String getCompanyPhoneNumber() {
        return companyPhoneNumber;
    }

    public void setCompanyPhoneNumber(String companyPhoneNumber) {
        this.companyPhoneNumber = companyPhoneNumber;
    }

    public String getCompanyFax() {
        return companyFax;
    }

    public void setCompanyFax(String companyFax) {
        this.companyFax = companyFax;
    }

    public String getCompanyEmail() {
        return companyEmail;
    }

    public void setCompanyEmail(String companyEmail) {
        this.companyEmail = companyEmail;
    }

    public String getDocumentTypeName() {
        return documentTypeName;
    }

    public void setDocumentTypeName(String documentTypeName) {
        this.documentTypeName = documentTypeName;
    }

    public String getDocumentTypeCode() {
        return documentTypeCode;
    }

    public void setDocumentTypeCode(String documentTypeCode) {
        this.documentTypeCode = documentTypeCode;
    }

    public Instant getReceiveTime() {
        return receiveTime;
    }

    public void setReceiveTime(Instant receiveTime) {
        this.receiveTime = receiveTime;
    }
}
