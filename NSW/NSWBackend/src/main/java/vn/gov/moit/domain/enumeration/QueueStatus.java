package vn.gov.moit.domain.enumeration;

import java.util.HashMap;
import java.util.Map;

public enum QueueStatus {

    Pending("Đang chờ"),

    Success("Thành công"),

    Failed("Thất bại"),

    Sent("Gửi"),

    Processing("Xử lý"),

    Retrying("Thử lại");

    private String value;

    private static Map map = new HashMap();

    private QueueStatus(String value){
        this.value = value;
    }

    static {
        for (QueueStatus queueStatus : QueueStatus.values()) {
            map.put(queueStatus.value, queueStatus);
        }
    }

    public static QueueStatus fromValue(String value) {
        return (QueueStatus) map.get(value);
    }

    public String getValue() {
        return value;
    }

}
