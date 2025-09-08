package vn.gov.moit.domain.enumeration;

import java.util.HashMap;
import java.util.Map;

/**
 * The TrangThaiTienChatEnum enumeration.
 */
public enum TrangThaiTienChatEnum {
    Ran("Rắn"),
    Longg("Lỏng"),
    Khi("Khí");


    private String value;

    private static Map map = new HashMap();

    private TrangThaiTienChatEnum(String value){
        this.value = value;
    }

    static {
        for (TrangThaiTienChatEnum loaiQuyTrinhEnum : TrangThaiTienChatEnum.values()) {
            map.put(loaiQuyTrinhEnum.value, loaiQuyTrinhEnum);
        }
    }

    public static TrangThaiTienChatEnum fromValue(String value) {
        return (TrangThaiTienChatEnum) map.get(value);
    }

    public String getValue() {
        return value;
    }

}
