package vn.gov.moit.domain.enumeration;

import java.util.HashMap;
import java.util.Map;

/**
 * The LoaiHoSoEnum enumeration.
 */
public enum LoaiHoSoEnum {
    HoSoCapMoi("Hồ Sơ Cấp Mới"),
    HoSoGiaHan("Hồ Sơ Gia Hạn");

    private String value;

    private static Map map = new HashMap();

    private LoaiHoSoEnum(String value){
        this.value = value;
    }

    static {
        for (LoaiHoSoEnum loaiHoSoEnum : LoaiHoSoEnum.values()) {
            map.put(loaiHoSoEnum.value, loaiHoSoEnum);
        }
    }

    public static LoaiHoSoEnum fromValue(String value) {
        return (LoaiHoSoEnum) map.get(value);
    }

    public String getValue() {
        return value;
    }

}
