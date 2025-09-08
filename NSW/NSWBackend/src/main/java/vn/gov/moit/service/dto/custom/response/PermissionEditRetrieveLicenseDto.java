package vn.gov.moit.service.dto.custom.response;

public class PermissionEditRetrieveLicenseDto {
    private boolean isEditLicense;
    private boolean isRetrieveLicense;

    public PermissionEditRetrieveLicenseDto() {
    }

    public PermissionEditRetrieveLicenseDto(boolean isEditLicense, boolean isRetrieveLicense) {
        this.isEditLicense = isEditLicense;
        this.isRetrieveLicense = isRetrieveLicense;
    }

    public boolean getIsEditLicense() {
        return isEditLicense;
    }

    public void setIsEditLicense(boolean editLicense) {
        isEditLicense = editLicense;
    }

    public boolean getIsRetrieveLicense() {
        return isRetrieveLicense;
    }

    public void setIsRetrieveLicense(boolean retrieveLicense) {
        isRetrieveLicense = retrieveLicense;
    }
}
