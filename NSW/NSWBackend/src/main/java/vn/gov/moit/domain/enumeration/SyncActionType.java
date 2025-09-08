package vn.gov.moit.domain.enumeration;

import java.util.HashMap;
import java.util.Map;

public enum SyncActionType {

    TU_CHOI_HO_SO("00"),
    NOP_HO_SO_MOI("01"),
    YEU_CAU_BO_SUNG("02"),
    BO_SUNG_HO_SO("03"),
    TIEP_NHAN_HO_SO("04"),
    YEU_CAU_THANH_TOAN("05"),
    THONG_TIN_THANH_TOAN("06"),
    YEU_CAU_THANH_TOAN_LAI("07"),
    TRA_KET_QUA("11"),
    GUI_TRANG_THAI_HO_SO("22"),
    TRAO_DOI_THONG_TIN("33"),
    GUI_THONG_TIN_VE_TAI_KHOAN("44");


    private String value;

    private static Map map = new HashMap();

    private SyncActionType(String value){
        this.value = value;
    }

    static {
        for (SyncActionType syncActionType : SyncActionType.values()) {
            map.put(syncActionType.value, syncActionType);
        }
    }

    public static SyncActionType fromValue(String value) {
        return (SyncActionType) map.get(value);
    }

    public String getValue() {
        return value;
    }

}
