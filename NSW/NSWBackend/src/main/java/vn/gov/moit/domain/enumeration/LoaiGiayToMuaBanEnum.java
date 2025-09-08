package vn.gov.moit.domain.enumeration;

import java.util.HashMap;
import java.util.Map;

/**
 * The LoaiGiayToMuaBanEnum enumeration.
 */
public enum LoaiGiayToMuaBanEnum {
    HopDong("Hợp Đồng"),
    HoaDon("Hóa Đơn"),
    ThoaThuanMuaBan("Thỏa Thuận Mua Bán"),
    DonDatHang("Đơn Đặt Hàng");

    private String value;

    private static Map map = new HashMap();

    private LoaiGiayToMuaBanEnum(String value){
        this.value = value;
    }

    static {
        for (LoaiGiayToMuaBanEnum loaiGiayToMuaBanEnum : LoaiGiayToMuaBanEnum.values()) {
            map.put(loaiGiayToMuaBanEnum.value, loaiGiayToMuaBanEnum);
        }
    }

    public static LoaiGiayToMuaBanEnum fromValue(String value) {
        return (LoaiGiayToMuaBanEnum) map.get(value);
    }

    public String getValue() {
        return value;
    }

}
