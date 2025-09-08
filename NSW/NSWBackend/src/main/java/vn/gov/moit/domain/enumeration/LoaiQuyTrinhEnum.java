package vn.gov.moit.domain.enumeration;

import java.util.HashMap;
import java.util.Map;

/**
 * Loai Quy Trinh
 */
public enum LoaiQuyTrinhEnum {
    QuyTrinhXuLyHoSo("Quy Trình Xử Lý Hồ Sơ"),
    QuyTrinhDieuChinhGiayPhep("Quy Trình Điều Chỉnh Giấy Phép"),
    QuyTrinhThuHoiGiayPhep("Quy Trình Thu Hồi Giấy Phép");


    private String value;

    private static Map map = new HashMap();

    private LoaiQuyTrinhEnum(String value){
        this.value = value;
    }

    static {
        for (LoaiQuyTrinhEnum loaiQuyTrinhEnum : LoaiQuyTrinhEnum.values()) {
            map.put(loaiQuyTrinhEnum.value, loaiQuyTrinhEnum);
        }
    }

    public static LoaiQuyTrinhEnum fromValue(String value) {
        return (LoaiQuyTrinhEnum) map.get(value);
    }

    public String getValue() {
        return value;
    }

}
