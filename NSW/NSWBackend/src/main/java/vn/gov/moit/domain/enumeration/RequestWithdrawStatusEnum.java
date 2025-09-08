package vn.gov.moit.domain.enumeration;

import java.util.HashMap;
import java.util.Map;

/**
 * The RequestWithdrawStatusEnum enumeration.
 */
public enum RequestWithdrawStatusEnum {
    /**
     * chờ xử lý
     */
    ChoXuLy("Chờ Xử Lý"),
    /**
     * đồng ý phê duyệt yêu cầu rút hồ sơ
     */
    PheDuyet("Phê Duyệt"),
    /**
     * từ chối yêu cầu rút hồ sơ
     */
    TuChoi("Từ Chối");


    private String value;

    private static Map map = new HashMap();

    private RequestWithdrawStatusEnum(String value){
        this.value = value;
    }

    static {
        for (RequestWithdrawStatusEnum requestWithdrawStatusEnum : RequestWithdrawStatusEnum.values()) {
            map.put(requestWithdrawStatusEnum.value, requestWithdrawStatusEnum);
        }
    }

    public static RequestWithdrawStatusEnum fromValue(String value) {
        return (RequestWithdrawStatusEnum) map.get(value);
    }

    public String getValue() {
        return value;
    }

}
