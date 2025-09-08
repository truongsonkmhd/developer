package vn.gov.moit.domain.enumeration;

import java.util.HashMap;
import java.util.Map;

/**
 * trạng thái gửi C04(BCA)
 */
public enum StatusSendCVC04Enum {
    ChuaGui("Chưa Gửi"),
    DaGui("Đã Gửi"),
    TuChoi("Từ Chối"),
    DongY("Đồng Ý");

    private String value;

    private static Map map = new HashMap();

    private StatusSendCVC04Enum(String value){
        this.value = value;
    }

    static {
        for (StatusSendCVC04Enum statusSendCVC04Enum : StatusSendCVC04Enum.values()) {
            map.put(statusSendCVC04Enum.value, statusSendCVC04Enum);
        }
    }

    public static StatusSendCVC04Enum fromValue(String value) {
        return (StatusSendCVC04Enum) map.get(value);
    }

    public String getValue() {
        return value;
    }

    }
