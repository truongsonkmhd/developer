package vn.gov.moit.domain.enumeration;

import java.util.HashMap;
import java.util.Map;

/**
 * The GiveBackRequestStatusEnum enumeration.
 */
public enum GiveBackRequestStatusEnum {
    /**
     * đã gửi
     */
    DaGui("Đã Gửi"),
    /**
     * từ chối
     */
    TuChoi("Từ chối"),
    /**
     * đồng ý
     */
    DongY("Đồng ý"),
    /**
     * chờ xử lý
     */
    ChoXyLy("Chờ Xử Lý"),
    /**
     * đã xử lý
     */
    DaXuLy("Đã Xử Lý");


    private String value;

    private static Map map = new HashMap();

    private GiveBackRequestStatusEnum(String value){
        this.value = value;
    }

    static {
        for (GiveBackRequestStatusEnum giveBackRequestStatusEnum : GiveBackRequestStatusEnum.values()) {
            map.put(giveBackRequestStatusEnum.value, giveBackRequestStatusEnum);
        }
    }

    public static GiveBackRequestStatusEnum fromValue(String value) {
        return (GiveBackRequestStatusEnum) map.get(value);
    }

    public String getValue() {
        return value;
    }
}
