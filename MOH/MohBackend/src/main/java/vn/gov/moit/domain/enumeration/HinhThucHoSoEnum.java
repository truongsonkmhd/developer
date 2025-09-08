package vn.gov.moit.domain.enumeration;

import java.util.HashMap;
import java.util.Map;

/**
 * The HinhThucHoSoEnum enumeration.
 */
public enum HinhThucHoSoEnum {
    XuatKhau("Xuất Khẩu"),
    NhapKhau("Nhập Khẩu");

    private String value;

    private static Map map = new HashMap();

    private HinhThucHoSoEnum(String value){
        this.value = value;
    }

    static {
        for (HinhThucHoSoEnum hinhThucHoSoEnum : HinhThucHoSoEnum.values()) {
            map.put(hinhThucHoSoEnum.value, hinhThucHoSoEnum);
        }
    }

    public static HinhThucHoSoEnum fromValue(String value) {
        return (HinhThucHoSoEnum) map.get(value);
    }

    public String getValue() {
        return value;
    }
}
