package vn.gov.moit.domain.enumeration;

import java.util.HashMap;
import java.util.Map;

/**
 * The RequestEditStatusEnum enumeration.
 */
public enum RequestEditStatusEnum {
    /**
     * chờ xử lý
     */
    ChoXuLy("Chờ Xử Lý"),
    /**
     * đồng ý phê duyệt yêu cầu sửa hồ sơ
     */
    PheDuyet("Phê Duyệt"),
    /**
     * từ chối yêu cầu sửa hồ sơ
     */
    TuChoi("Từ Chối");


    private String value;

    private static Map map = new HashMap();

    private RequestEditStatusEnum(String value){
        this.value = value;
    }

    static {
        for (RequestEditStatusEnum requestEditStatusEnum : RequestEditStatusEnum.values()) {
            map.put(requestEditStatusEnum.value, requestEditStatusEnum);
        }
    }

    public static RequestEditStatusEnum fromValue(String value) {
        return (RequestEditStatusEnum) map.get(value);
    }

    public String getValue() {
        return value;
    }

}
