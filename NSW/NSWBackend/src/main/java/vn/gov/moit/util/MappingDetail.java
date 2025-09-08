package vn.gov.moit.util;

import java.util.Map;

public interface MappingDetail {

    public static Map<String, String> DocumentProcessorToHSMoi_Map = Map.ofEntries(
        Map.entry("companyCode", "ma_so_thue"),
        Map.entry("companyName", "ten_dn"),
        Map.entry("address", "dia_chi"),
        Map.entry("companyPhoneNumber", "dien_thoai_dn"),
        Map.entry("companyFax", "fax_dn"),
        Map.entry("companyEmail", "email_dn")
    );

    public static Map<String, String> DocumentAttachmentToTeptin_Map = Map.ofEntries(
        Map.entry("fileBase64Content", "noi_dung"),
        Map.entry("fileName", "ten"),
        Map.entry("docAttachmentTypeCode", "loai")
    );

    public static Map<String, String> YCNopPhiToInvoice_Map = Map.ofEntries(
        Map.entry("noi_dung", "message"),
        Map.entry("ngay_xu_ly", "paymentDate"),
        Map.entry("nguoi_xu_ly", "handler")
    );

    public static Map<String, String> LePhiToAmountRepayable = Map.ofEntries(
        Map.entry("stt", "stt"),
        Map.entry("ten", "name"),
        Map.entry("ma", "code"),
        Map.entry("so_tien", "amount"),
        Map.entry("ghi_chu", "description")
    );

    public static final Map<String, String> YCNopPhiToPaymentInfor_Map = Map.ofEntries(
        Map.entry("so_tai_khoan","bankAccountNumber"),
        Map.entry("chu_tai_khoan", "bankAccountName"),
        Map.entry("ngan_hang", "bankName")
    );

    public static final Map<String, String> Document01ToHSMoi01_Map = Map.ofEntries(
        Map.entry("certATTPNumber", "so_gcncs_attp"),
        Map.entry("certATTPIssuedDate", "ngay_cap"),
        Map.entry("certATTPIssuedBy", "noi_cap"),
        Map.entry("productName", "ten_san_pham"),
        Map.entry("ingredients", "thanh_phan"),
//        Map.entry("qualityIndicators", "chi_tieu_chat_luong"),
        Map.entry("productExpiryDate", "thoi_gian_su_dung"),
        Map.entry("packageInfo", "quy_cach_dong_goi"),
        Map.entry("nationalTechnicalRegulations", "quy_chuan_ky_thuat"),
        Map.entry("nationalStandard", "tieu_chuan_quoc_gia"),
        Map.entry("circularsOfMinistriesAndBranches", "thong_tu_bo_nganh"),
        Map.entry("localTechnicalStandards", "quy_chuan_ky_thuat_dp"),
        Map.entry("internationalStandards", "tieu_chuan_quoc_te"),
        Map.entry("manufacturerStandards", "tieu_chuan_san_xuat"),
        Map.entry("productAnnouncementNumber", "so_dang_ky")
    );

    public static final Map<String, String> DocumentDetailAttachmentToMauNhanSP_Map = Map.ofEntries(
        Map.entry("fileBase64Content", "noi_dung"),
        Map.entry("fileName", "ten")
    );

    public static final Map<String, String> Document09ToHSMoi09_Map = Map.ofEntries(
        Map.entry("certATTPNumber", "so_gcncs_attp"),
        Map.entry("certATTPIssuedDate", "ngay_cap"),
        Map.entry("certATTPIssuedBy", "noi_cap"),
        Map.entry("productName", "ten_san_pham"),
        Map.entry("ingredients", "thanh_phan"),
        Map.entry("quality_indicators", "chi_tieu_chat_luong"),
        Map.entry("productExpiryDate", "thoi_gian_su_dung"),
        Map.entry("packageInfo", "quy_cach_dong_goi"),
        Map.entry("nationalTechnicalRegulations", "quy_chuan_ky_thuat"),
        Map.entry("nationalStandard", "tieu_chuan_quoc_gia"),
        Map.entry("circularsOfMinistriesAndBranches", "thong_tu_bo_nganh"),
        Map.entry("localTechnicalStandards", "quy_chuan_ky_thuat_dp"),
        Map.entry("internationalStandards", "tieu_chuan_quoc_te"),
        Map.entry("manufacturer_standards", "tieu_chuan_san_xuat"),
        Map.entry("productAnnouncementNumber", "so_dang_ky")
    );

    public static final Map<String, String> Document03ToHSMoi03_Map = Map.ofEntries(
        Map.entry("nameDocuments", "so_don_dk"),
        Map.entry("advertisingMedia", "phuongtien_qc")
    );

    public static final Map<String, String> AdvertisingProductToNoiDungQC_Map = Map.ofEntries(
        Map.entry("productName", "ten_sanpham"),
        Map.entry("cerCodeOfProdDeclaration", "so_ky_hieu"),
        Map.entry("cerDateOfProdDeclaration", "ngay_tiep_nhan")
    );

    public static final Map<String, String> QualityIndicatorsToChiTieuChatLuong_Map = Map.ofEntries(
        Map.entry("stt", "stt"),
        Map.entry("name", "ten"),
        Map.entry("unit", "don_vi_tinh"),
        Map.entry("declaredValue", "muc_cong_bo")
    );


    public static Map<String, String> BienLaiToPaymentReceipt = Map.ofEntries(
        Map.entry("so", "code"),
        Map.entry("ten_le_phi", "receiptName"),
        Map.entry("ma_ho_so", "nswCode"),
        Map.entry("ten_doanh_nghiep", "companyName"),
        Map.entry("ngay_ky", "payReceiptDate"),
        Map.entry("ma_so_thue", "companyCode"),
        Map.entry("dia_chi", "companyAddress"),
        Map.entry("so_tien", "amount"),
        Map.entry("hinh_thuc_thanh_toan", "formPay"),
        Map.entry("ten_nguoi_thu_tien", "moneyCollector")
    );

}
