package vn.gov.moit.service.dto.custom.request.dvc;

import java.time.Instant;
import java.util.List;
import lombok.*;
import lombok.experimental.FieldNameConstants;

public class DongBoHoSoMC {

    // Bắt buộc
    private String maHoSo;
    private String maTTHC;
    private String tenTTHC;
    private String maLinhVuc;
    private String tenLinhVuc;
    /**
     * LayDanhMucDoiTuong
     */
    private String loaiDoiTuong;
    private String maDoiTuong;
    private Instant ngayTiepNhan;
    /**
     * LayDanhMucTrangThaiHoSo
     */
    private String trangThaiHoSo;
    /**
     * 0 - Trả kết quả tại bộ phận tiếp nhận và trả kết quả;
     * 1 - Trả kết quả qua đường bưu điện.
     * 3 – Trả kết quả điện tử
     */
    private Integer hinhThuc;
    private String donViXuLy;

    /**
     * 1: Nộp từ Cổng DVC Quốc gia
     * 2: Nôp từ Cổng DVC của BNĐP
     */
    private String noiNopHoSo;
    /**
     * 0: không
     * 1: có
     */
    private String hoSoCoThanhPhanSoHoa;
    /**
     * 0: không
     * 1: có
     */
    private String taiKhoanDuocXacThucVoiVNeID;
    /**
     * 0: Hồ sơ không phát sinh thanh toán
     * 1: Thanh toán trực tuyến trên cổng DVCQG
     * 2: Thanh toán trực tuyến qua Cổng thanh toán BNĐP
     * 3: Thanh toán trực tiếp
     */
    private String duocThanhToanTrucTuyen;
    private String ngayTuChoi;
    private String ngayNopHoSo;
    private List<DinhDanhCHS> dinhDanhCHS;
    private List<KetNoiCSDL> dsKetNoiCSDL;

    // Không bắt buộc
    /**
     * 1. trực tiếp
     * 2. Nộp trực tuyến
     * 3. Nộp qua bưu chính công ích
     */
    private String kenhThucHien;
    private String chuHoSo;
    private String thongTinKhac;
    private String email;
    private String fax;
    private String soDienThoai;
    private String trichYeuHoSo;
    private Instant ngayHenTra;
    private Instant ngayTra;
    private Boolean thongTinTra;
    private Instant ngayKetThucXuLy;
    private String ghiChu;

    private List<TaiLieuNop> taiLieuNop;
    private List<LePhi> danhSachLePhi;
    private List<TepDinhKemKhac> danhSachTepDinhKemKhac;
    private List<HoSoBoSung> danhSachHoSoBoSung;
    private List<GiayToKetQua> danhSachGiayToKetQua;

    public String getTenTTHC() {
        return tenTTHC;
    }

    public void setTenTTHC(String tenTTHC) {
        this.tenTTHC = tenTTHC;
    }

    public String getMaLinhVuc() {
        return maLinhVuc;
    }

    public void setMaLinhVuc(String maLinhVuc) {
        this.maLinhVuc = maLinhVuc;
    }

    public String getTenLinhVuc() {
        return tenLinhVuc;
    }

    public void setTenLinhVuc(String tenLinhVuc) {
        this.tenLinhVuc = tenLinhVuc;
    }

    public String getLoaiDoiTuong() {
        return loaiDoiTuong;
    }

    public void setLoaiDoiTuong(String loaiDoiTuong) {
        this.loaiDoiTuong = loaiDoiTuong;
    }

    public String getMaDoiTuong() {
        return maDoiTuong;
    }

    public void setMaDoiTuong(String maDoiTuong) {
        this.maDoiTuong = maDoiTuong;
    }

    public Instant getNgayTiepNhan() {
        return ngayTiepNhan;
    }

    public void setNgayTiepNhan(Instant ngayTiepNhan) {
        this.ngayTiepNhan = ngayTiepNhan;
    }

    public String getTrangThaiHoSo() {
        return trangThaiHoSo;
    }

    public void setTrangThaiHoSo(String trangThaiHoSo) {
        this.trangThaiHoSo = trangThaiHoSo;
    }

    public String getMaTTHC() {
        return maTTHC;
    }

    public void setMaTTHC(String maTTHC) {
        this.maTTHC = maTTHC;
    }

    public String getNoiNopHoSo() {
        return noiNopHoSo;
    }

    public void setNoiNopHoSo(String noiNopHoSo) {
        this.noiNopHoSo = noiNopHoSo;
    }

    public String getDonViXuLy() {
        return donViXuLy;
    }

    public void setDonViXuLy(String donViXuLy) {
        this.donViXuLy = donViXuLy;
    }

    public Integer getHinhThuc() {
        return hinhThuc;
    }

    public void setHinhThuc(Integer hinhThuc) {
        this.hinhThuc = hinhThuc;
    }

    public String getMaHoSo() {
        return maHoSo;
    }

    public void setMaHoSo(String maHoSo) {
        this.maHoSo = maHoSo;
    }

    public String getDuocThanhToanTrucTuyen() {
        return duocThanhToanTrucTuyen;
    }

    public void setDuocThanhToanTrucTuyen(String duocThanhToanTrucTuyen) {
        this.duocThanhToanTrucTuyen = duocThanhToanTrucTuyen;
    }

    public String getNgayTuChoi() {
        return ngayTuChoi;
    }

    public void setNgayTuChoi(String ngayTuChoi) {
        this.ngayTuChoi = ngayTuChoi;
    }

    public String getTaiKhoanDuocXacThucVoiVNeID() {
        return taiKhoanDuocXacThucVoiVNeID;
    }

    public void setTaiKhoanDuocXacThucVoiVNeID(String taiKhoanDuocXacThucVoiVNeID) {
        this.taiKhoanDuocXacThucVoiVNeID = taiKhoanDuocXacThucVoiVNeID;
    }

    public String getHoSoCoThanhPhanSoHoa() {
        return hoSoCoThanhPhanSoHoa;
    }

    public void setHoSoCoThanhPhanSoHoa(String hoSoCoThanhPhanSoHoa) {
        this.hoSoCoThanhPhanSoHoa = hoSoCoThanhPhanSoHoa;
    }

    public Boolean getThongTinTra() {
        return thongTinTra;
    }

    public void setThongTinTra(Boolean thongTinTra) {
        this.thongTinTra = thongTinTra;
    }

    public List<GiayToKetQua> getDanhSachGiayToKetQua() {
        return danhSachGiayToKetQua;
    }

    public void setDanhSachGiayToKetQua(List<GiayToKetQua> danhSachGiayToKetQua) {
        this.danhSachGiayToKetQua = danhSachGiayToKetQua;
    }

    public List<HoSoBoSung> getDanhSachHoSoBoSung() {
        return danhSachHoSoBoSung;
    }

    public void setDanhSachHoSoBoSung(List<HoSoBoSung> danhSachHoSoBoSung) {
        this.danhSachHoSoBoSung = danhSachHoSoBoSung;
    }

    public List<TepDinhKemKhac> getDanhSachTepDinhKemKhac() {
        return danhSachTepDinhKemKhac;
    }

    public void setDanhSachTepDinhKemKhac(List<TepDinhKemKhac> danhSachTepDinhKemKhac) {
        this.danhSachTepDinhKemKhac = danhSachTepDinhKemKhac;
    }

    public List<LePhi> getDanhSachLePhi() {
        return danhSachLePhi;
    }

    public void setDanhSachLePhi(List<LePhi> danhSachLePhi) {
        this.danhSachLePhi = danhSachLePhi;
    }

    public List<TaiLieuNop> getTaiLieuNop() {
        return taiLieuNop;
    }

    public void setTaiLieuNop(List<TaiLieuNop> taiLieuNop) {
        this.taiLieuNop = taiLieuNop;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public Instant getNgayKetThucXuLy() {
        return ngayKetThucXuLy;
    }

    public void setNgayKetThucXuLy(Instant ngayKetThucXuLy) {
        this.ngayKetThucXuLy = ngayKetThucXuLy;
    }

    public Instant getNgayTra() {
        return ngayTra;
    }

    public void setNgayTra(Instant ngayTra) {
        this.ngayTra = ngayTra;
    }

    public Instant getNgayHenTra() {
        return ngayHenTra;
    }

    public void setNgayHenTra(Instant ngayHenTra) {
        this.ngayHenTra = ngayHenTra;
    }

    public String getTrichYeuHoSo() {
        return trichYeuHoSo;
    }

    public void setTrichYeuHoSo(String trichYeuHoSo) {
        this.trichYeuHoSo = trichYeuHoSo;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getFax() {
        return fax;
    }

    public void setFax(String fax) {
        this.fax = fax;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getThongTinKhac() {
        return thongTinKhac;
    }

    public void setThongTinKhac(String thongTinKhac) {
        this.thongTinKhac = thongTinKhac;
    }

    public String getChuHoSo() {
        return chuHoSo;
    }

    public void setChuHoSo(String chuHoSo) {
        this.chuHoSo = chuHoSo;
    }

    public String getKenhThucHien() {
        return kenhThucHien;
    }

    public void setKenhThucHien(String kenhThucHien) {
        this.kenhThucHien = kenhThucHien;
    }

    public List<KetNoiCSDL> getDsKetNoiCSDL() {
        return dsKetNoiCSDL;
    }

    public void setDsKetNoiCSDL(List<KetNoiCSDL> dsKetNoiCSDL) {
        this.dsKetNoiCSDL = dsKetNoiCSDL;
    }

    public List<DinhDanhCHS> getDinhDanhCHS() {
        return dinhDanhCHS;
    }

    public void setDinhDanhCHS(List<DinhDanhCHS> dinhDanhCHS) {
        this.dinhDanhCHS = dinhDanhCHS;
    }

    public String getNgayNopHoSo() {
        return ngayNopHoSo;
    }

    public void setNgayNopHoSo(String ngayNopHoSo) {
        this.ngayNopHoSo = ngayNopHoSo;
    }
}
