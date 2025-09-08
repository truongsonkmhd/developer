package vn.gov.moit.domain.enumeration;

import java.util.HashMap;
import java.util.Map;

/**
 * loai User
 */
public enum UserTypeEnum {
    /**
     * user trên AD (Active Directory)
     */
    ADUser("Active Directory User"),
    /**
     *
     */
    EIDUser("eId user"),
    /**
     * user trong nội bộ app
     */
    InternalUser("Internal User");

    private String value;

    private static Map map = new HashMap();

    private UserTypeEnum(String value){
        this.value = value;
    }

    static {
        for (UserTypeEnum userTypeEnum : UserTypeEnum.values()) {
            map.put(userTypeEnum.value, userTypeEnum);
        }
    }

    public static UserTypeEnum fromValue(String value) {
        return (UserTypeEnum) map.get(value);
    }

    public String getValue() {
        return value;
    }
}
