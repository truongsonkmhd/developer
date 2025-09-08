import { IDocumentTypeModel } from './DocumentType.Model';
import { IProcessesModel } from './Processes.Model';

export interface IDocumentModel {
    id?: string;
    name?: string;
    code?: string;
    nswCode?: string;
    receiveTime?: string;
    lastModifiedTime?: string;
    statusName?: any;
    statusCode?: any;
    oldStatusId?: any;
    nswStatusName?: string;
    nswStatusCode?: string;
    oldNswStatusId?: string;
    documentTypeCode?: string;
    documentTypeName?: string;
    processingStepName?: any;
    taxCode?: string;
    companyName?: string;
    tenThuTuc?: string;
    loaiThuTuc?: string;
    companyCode?: string;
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
    certBussinessRegistryIssuedDate?: string;
    loaiHinh?: string;
    productionAddress?: string;
    productionPhoneNumber?: string;
    productionFax?: string;
    productionEmail?: any;
    productionProvinceCode?: string;
    productionProvinceName?: string;
    productionDistrictCode?: string;
    productionDistrictName?: string;
    productionWardCode?: string;
    productionWardName?: string;
    purpose?: string;
    imExportStartDate?: string;
    imExportEndDate?: string;
    imExportNumberOfTimes?: any;
    hinhThuc?: string;
    loaiHoSo?: string;
    licensedNumber?: any;
    extensionReason?: any;
    loaiGiayToMuaBan?: string;
    contractNumber?: string;
    contractSignedDate?: string;
    contractCompanyName?: string;
    termsContent?: string;
    processDeadlineTime?: any;
    completedTime?: any;
    isCompleted?: boolean;
    isLicensed?: boolean;
    isEditLicense?: boolean;
    isProcessingEditLicense?: any;
    requestEditLicenseUserName?: any;
    requestEditLicenseUserCode?: any;
    requestEditLicenseTime?: any;
    approveEditLicenseUserName?: any;
    approveEditLicenseUserCode?: any;
    approveEditLicenseTime?: any;
    isRetrieveLicense?: boolean;
    isProcessingRetrieveLicense?: any;
    requestRetrieveLicenseUserName?: any;
    requestRetrieveLicenseUserCode?: any;
    requestRetrieveLicenseTime?: any;
    approveRetrieveLicenseUserName?: any;
    approveRetrieveLicenseUserCode?: any;
    approveRetrieveLicenseTime?: any;
    isNswRequestEdit?: boolean;
    isNswWithdraw?: any;
    stepStt?: any;
    expertName?: any;
    expertCode?: any;
    expertProcessDate?: any;
    issuedByName?: any;
    issuedByCode?: any;
    issuedDate?: any;
    modifiedDate?: any;
    process?: IProcessesModel;
    editLicenseProcess?: IProcessesModel;
    retrieveLicenseProcess?: IProcessesModel;
    license?: any;
    documentType?: IDocumentTypeModel;
    expert?: any;
    issuedBy?: any;
    requestEditLicenseUser?: any;
    approveEditLicenseUser?: any;
    requestRetrieveLicenseUser?: any;
    approveRetrieveLicenseUser?: any;
    status?: any;
    nswStatus?: any;
    province?: any;
    district?: any;
    ward?: any;
    productionProvince?: any;
    productionDistrict?: any;
    productionWard?: any;
    stepStatusName?: string;
}
export const HinhThucHoSo = ['NhapKhau', 'XuatKhau'];
export const HinhThucValue = {
    NHAPKHAU: 'NhapKhau',
    XUATKHAU: 'XuatKhau',
};
export const LoaiHinhENUM = {
    SANXUAT: 'SanXuat',
    KINHDOANH: 'KinhDoanh',
    SUDUNG: 'SuDung',
    SANXUATVAKINHDOANH: 'SanXuatVaKinhDoanh',
};
export const TrangThaiHoSo = {
    DARUTHOSO: 'WITHDRAW_DOC',
    DACAPPHEP: 'LICENSING_NSW_DOC',
};

export const LoaiGiayToMuaBan = {
    HOPDONG: 'HopDong',
    HOADON: 'HoaDon',
    THOATHUANMUABAN: 'ThoaThuanMuaBan',
    DONDATHANG: 'DonDatHang',
};
export const LoaiHoSoEnum = [
    {
        value: 'HoSoCapMoi',
    },
    { value: 'HoSoGiaHan' },
];

export interface IInvoice {
    id?: string;
    idInFileServer?: string;
    link?: string;
    paymentInfor?: IPaymentInfo;
    paymentCode?: string;
    message?: string;
    code?: string;
    fileBase64Content?: string;
    fileName?: string;
    paymentDate?: string;
    phone?: string;
    isPaid?: boolean;
    handler?: string;
    invoiceNumber?: string;
}

export interface IPaymentInfo{
    id?: string;
    idInFileServer?: string;
    fileBase64Content?: string;
    fileName?: string;
    document?: IDocumentModel;
    message?: string;
    bankName?: string;
    bankAccountName?: string;
    bankAccountNumber?: string;
    amountRePayables?: IAmountRePayable[];
}
export interface IAmountRePayable{
    stt?: number;
    name?: string;
    code?: string;
    amount?: string;
    currencyName?: string;
    currencyCode?: string;
    description?: string;
}
export const LoaiThuTuc = {
    THUTUC1: '1.001422',
    THUTUC9: '1.001411',
    QUANGCAO: '1.006424',
    THUTUC4: '1.008435',
};
