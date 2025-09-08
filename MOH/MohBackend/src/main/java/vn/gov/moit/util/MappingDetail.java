package vn.gov.moit.util;

import java.util.Map;

public interface MappingDetail {

    public static final Map<String, String> HSMoiToDocument_Map = Map.ofEntries(
        Map.entry("ma_so_thue", "companyCode"),
        Map.entry("ten_dn", "companyName"),
        Map.entry("dia_chi", "address"),
        Map.entry("dien_thoai_dn", "companyPhoneNumber"),
        Map.entry("fax_dn", "companyFax"),
        Map.entry("email_dn", "companyEmail"),
        Map.entry("ma_tinh_thanhpho", "provinceCode"),
        Map.entry("tinh_thanhpho", "provinceName"),
        Map.entry("ma_phuong_xa", "wardCode"),
        Map.entry("phuong_xa", "wardName"),
        Map.entry("ma_tinh_thanhpho_co_so_sx", "productionProvinceCode"),
        Map.entry("tinh_thanhpho_co_so_sx", "productionProvinceName"),
        Map.entry("ma_phuong_xa_co_so_sx", "productionWardCode"),
        Map.entry("phuong_xa_co_so_sx", "productionWardName"),
        Map.entry("ten_nguoi_ky", "signer"),
        Map.entry("chuc_danh", "signerPosition"),
        Map.entry("dia_diem_ky", "signPlace"),
        Map.entry("ten_dia_chi_co_so_sx", "productionAddress"),
        Map.entry("ngay_ky", "signDate")
    );

    public static final Map<String, String> DSTepTinToDocumentAttachment_Map = Map.ofEntries(
        Map.entry("noi_dung", "fileBase64Content"),
        Map.entry("ten", "fileName"),
        Map.entry("loai", "docAttachmentTypeCode")
    );

    public static final Map<String, String> DocumentPaymentInfoToYCNopPhi_Map = Map.ofEntries(
        Map.entry("bankName", "ngan_hang"),
        Map.entry("bankAccountNumber", "so_tai_khoan"),
        Map.entry("bankAccountName", "chu_tai_khoan"),
        Map.entry("requestPaymentTime", "ngay_xu_ly")
    );

    public static final Map<String, String> AmountRePayableToLePhi_Map = Map.ofEntries(
        Map.entry("stt", "stt"),
        Map.entry("name", "ten"),
        Map.entry("code", "ma"),
        Map.entry("amount", "so_tien"),
        Map.entry("description", "ghi_chu")
    );

    public static final Map<String, String> HSMoi01ToDocument01_Map = Map.ofEntries(
        Map.entry("so_gcncs_attp", "certATTPNumber"),
        Map.entry("ngay_cap", "certATTPIssuedDate"),
        Map.entry("noi_cap", "certATTPIssuedBy"),
        Map.entry("ten_san_pham", "productName"),
        Map.entry("thanh_phan", "ingredients"),
//        Map.entry("chi_tieu_chat_luong", "qualityIndicators"),
        Map.entry("thoi_gian_su_dung", "productExpiryDate"),
        Map.entry("quy_cach_dong_goi", "packageInfo"),
        Map.entry("quy_chuan_ky_thuat", "nationalTechnicalRegulations"),
        Map.entry("tieu_chuan_quoc_gia", "nationalStandard"),
        Map.entry("thong_tu_bo_nganh", "circularsOfMinistriesAndBranches"),
        Map.entry("quy_chuan_ky_thuat_dp", "localTechnicalStandards"),
        Map.entry("tieu_chuan_quoc_te", "internationalStandards"),
        Map.entry("tieu_chuan_san_xuat", "manufacturerStandards"),
        Map.entry("so_dang_ky", "productAnnouncementNumber")
    );

    public static final Map<String, String> HSMoi09ToDocument09_Map = Map.ofEntries(
        Map.entry("so_gcncs_attp", "certATTPNumber"),
        Map.entry("ngay_cap", "certATTPIssuedDate"),
        Map.entry("noi_cap", "certATTPIssuedBy"),
        Map.entry("ten_san_pham", "productName"),
        Map.entry("thanh_phan", "ingredients"),
//        Map.entry("chi_tieu_chat_luong", "quality_indicators"),
        Map.entry("thoi_gian_su_dung", "productExpiryDate"),
        Map.entry("quy_cach_dong_goi", "packageInfo"),
        Map.entry("quy_chuan_ky_thuat", "nationalTechnicalRegulations"),
        Map.entry("tieu_chuan_quoc_gia", "nationalStandard"),
        Map.entry("thong_tu_bo_nganh", "circularsOfMinistriesAndBranches"),
        Map.entry("quy_chuan_ky_thuat_dp", "localTechnicalStandards"),
        Map.entry("tieu_chuan_quoc_te", "internationalStandards"),
        Map.entry("tieu_chuan_san_xuat", "manufacturer_standards"),
        Map.entry("so_dang_ky", "productAnnouncementNumber")
    );

    public static final Map<String, String> HSMoi03ToDocument03_Map = Map.ofEntries(
        Map.entry("so_don_dk", "nameDocuments"),
        Map.entry("phuongtien_qc", "advertisingMedia")
    );

    public static final Map<String, String> NoiDungQCToAdvertisingProduct_Map = Map.ofEntries(
        Map.entry("ten_sanpham", "productName"),
        Map.entry("so_ky_hieu", "cerCodeOfProdDeclaration"),
        Map.entry("ngay_tiep_nhan", "cerDateOfProdDeclaration")
    );

    public static final Map<String, String> MauNhanSpToDocumentDetailAttachment_Map = Map.ofEntries(
        Map.entry("ten", "fileName"),
        Map.entry("noi_dung", "fileBase64Content")
    );

    public static final Map<String, String> ChiTieuChatLuongToQualityIndicators_Map = Map.ofEntries(
        Map.entry("stt", "stt"),
        Map.entry("ten", "name"),
        Map.entry("don_vi_tinh", "unit"),
        Map.entry("muc_cong_bo", "declaredValue")
    );

}
