package vn.gov.moit.constant;

import vn.gov.moit.domain.enumeration.SyncActionType;

import java.util.HashMap;
import java.util.Map;

public enum ErrorSynDvc {
    SEND_ERROR("Lỗi trong quá trình gửi message vào queue");

    private String value;

    private static Map map = new HashMap();

    private ErrorSynDvc(String value){
        this.value = value;
    }

    static {
        for (ErrorSynDvc errorSynDvc : ErrorSynDvc.values()) {
            map.put(errorSynDvc.value, errorSynDvc);
        }
    }

    public static SyncActionType fromValue(String value) {
        return (SyncActionType) map.get(value);
    }

    public String getValue() {
        return value;
    }
}
