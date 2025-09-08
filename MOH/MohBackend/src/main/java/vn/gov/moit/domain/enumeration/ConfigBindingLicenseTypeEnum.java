package vn.gov.moit.domain.enumeration;

import java.util.HashMap;
import java.util.Map;

/**
 * loại dữ liệu binding
 */
public enum ConfigBindingLicenseTypeEnum {
    /**
     * dữ liệu thường (string, number, instant, ...)
     */
    Normal("Dữ liệu thường"),
    /**
     *  dữ liệu richText
     */
    RicText("Dữ liệu RichText"),
    /**
     * dữ liệu binding cần nối từ iterator (nối chuỗi theo dạng "name1, name2")
     */
    List("Dữ liệu dạng Iterator"),
    /**
     * dữ liệu binding vào table
     */
    Table("Dữ liệu bảng"),
    /**
     * dữ liệu binding cần nối từ iterator (nối chuỗi theo template)
     */
    CustomList("Dữ liệu dạng Iterator(Cần custom lại để binding)");

    private String value;

    private static Map map = new HashMap();

    private ConfigBindingLicenseTypeEnum(String value) {
        this.value = value;
    }

    static {
        for (ConfigBindingLicenseTypeEnum configBindingLicenseTypeEnum : ConfigBindingLicenseTypeEnum.values()) {
            map.put(configBindingLicenseTypeEnum.value, configBindingLicenseTypeEnum);
        }
    }

    public static ConfigBindingLicenseTypeEnum fromValue(String value) {
        return (ConfigBindingLicenseTypeEnum) map.get(value);
    }

    public String getValue() {
        return value;
    }
}
