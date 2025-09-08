export interface ICompanyModel {
    id?: string;
    taxCode?: string;
    companyName?: string;
    address?: string;
    companyPhoneNumber?: string;
    companyFax?: string;
    companyEmail?: string;
    provinceCode?: string;
    provinceName?: string;
    districtCode?: string;
    districtName?: string;
    wardCode?: string;
    wardName?: string;
    representativeName?: any;
    contactName?: string;
    contactEmail?: string;
    contactPhoneNumber?: string;
    certBussinessRegistryNumber?: string;
    certBussinessRegistryIssuedBy?: string;
    certBussinessRegistryIssuedDate?: any;
    quantityDocLicensed?: number;
    quantityDocSubmit?: number;
    drugPrecursorList?: any;
}
