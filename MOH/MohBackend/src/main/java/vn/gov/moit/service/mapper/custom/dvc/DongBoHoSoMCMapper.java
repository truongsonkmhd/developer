package vn.gov.moit.service.mapper.custom.dvc;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import vn.gov.moit.domain.Document;
import vn.gov.moit.service.dto.custom.request.dvc.DongBoHoSoMC;

@Mapper(componentModel = "spring")
public interface DongBoHoSoMCMapper {
    @Mapping(target = "maHoSo", source = "nswCode")
    @Mapping(target = "maTTHC", source = "documentTypeCode")
    @Mapping(target = "tenTTHC", source = "documentTypeName")
    @Mapping(target = "ngayTiepNhan", source = "receiveTime")
    @Mapping(target = "hinhThuc", constant = "0") // Trả kết quả tại bộ phận tiếp nhận và trả kết quả;
    @Mapping(target = "donViXuLy", constant = "Bộ y tế")
    @Mapping(target = "noiNopHoSo", constant = "2") // Nôp từ Cổng DVC của BNĐP
    @Mapping(target = "hoSoCoThanhPhanSoHoa", constant = "1") // Đã được số hóa
    @Mapping(target = "taiKhoanDuocXacThucVoiVNeID", constant = "1") // tài khoản được xác thực với VNeId
    @Mapping(target = "duocThanhToanTrucTuyen", constant = "2") // Thanh toán trực tuyến qua Cổng thanh toán BNĐP
    @Mapping(target = "kenhThucHien", constant = "2") // Nộp trực tuyến
    @Mapping(target = "email", source = "companyEmail")
    @Mapping(target = "fax", source = "companyFax")
    @Mapping(target = "soDienThoai", source = "companyPhoneNumber")
    @Mapping(target = "ngayHenTra", source = "processDeadlineTime")
    @Mapping(target = "ngayKetThucXuLy", source = "completedTime")
    @Mapping(target = "loaiDoiTuong", constant = "2") // doanh nghiệp
    @Mapping(target = "maDoiTuong", constant = "")
    @Mapping(target = "chuHoSo", constant = "")
    @Mapping(target = "thongTinKhac", constant = "")
    @Mapping(target = "trichYeuHoSo", constant = "")
    @Mapping(target = "thongTinTra", constant = "false")
    @Mapping(target = "ghiChu", constant = "")
    @Mapping(target = "taiLieuNop", ignore = true)
    @Mapping(target = "danhSachLePhi", ignore = true)
    @Mapping(target = "danhSachTepDinhKemKhac", ignore = true)
    @Mapping(target = "danhSachHoSoBoSung", ignore = true)
    @Mapping(target = "danhSachGiayToKetQua", ignore = true)
    @Mapping(target = "dinhDanhCHS", ignore = true)
    @Mapping(target = "dsKetNoiCSDL", ignore = true)
    //    @Mapping(target = "trangThaiHoSo", )
    //    @Mapping(target = "maLinhVuc")
    //    @Mapping(target = "tenLinhVuc"
    //    @Mapping(target = "ngayTuChoi", source="") thiếu trường
    //    @Mapping(target = "ngayNopHoSo", source="createdDate") thiếu trường
    //    @Mapping(target = "ngayTra", source = "processDeadlineTime") // thiếu trường
    DongBoHoSoMC toDongBoHoSoMC(Document document);
}
