package vn.gov.moit.domain.enumeration;

import java.util.HashMap;
import java.util.Map;

/**
 * The LoaiHinhEnum enumeration.
 */
public enum LoaiHinhEnum {
    SanXuat("Sản Xuất"),
    KinhDoanh("Kinh Doanh"),
    SuDung("Sử Dụng"),
    SanXuatVaKinhDoanh("Sản Xuất Và Kinh Doanh");

    private String value;

    private static Map map = new HashMap();

    private LoaiHinhEnum(String value){
        this.value = value;
    }

    static {
        for (LoaiHinhEnum loaiHinhEnum : LoaiHinhEnum.values()) {
            map.put(loaiHinhEnum.value, loaiHinhEnum);
        }
    }

    public static LoaiHinhEnum fromValue(String value) {
        return (LoaiHinhEnum) map.get(value);
    }

    public String getValue() {
        return value;
    }

}
