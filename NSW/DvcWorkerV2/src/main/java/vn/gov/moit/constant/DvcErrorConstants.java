package vn.gov.moit.constant;

import java.util.HashMap;
import java.util.Map;

public final class DvcErrorConstants {

    // Internal error codes (do hệ thống nội bộ tạo ra)
    public static final String INTERNAL_ERROR_INVALID_RESPONSE = "98";
    public static final String INTERNAL_ERROR_SYSTEM_ERROR = "99";
    public static final String INTERNAL_ERROR_UNSUPPORTED_ACTION = "97";

    // DVC response error codes (do DVC trả về)
    public static final String DVC_SUCCESS = "00";
    public static final String DVC_ERROR_SENDER_INVALID = "01";
    public static final String DVC_ERROR_RECEIVER_INVALID = "02";
    public static final String DVC_ERROR_MISSING_FUNCTION = "03";
    public static final String DVC_ERROR_PROCEDURE_NOT_EXIST = "04";
    public static final String DVC_ERROR_XML_VALIDATION = "05";
    public static final String DVC_ERROR_CLASSCODE_INVALID = "06";
    public static final String DVC_ERROR_DUPLICATE_MESSAGE = "07";
    public static final String DVC_ERROR_XML_FORMAT = "08";
    public static final String DVC_ERROR_SYSTEM_UNAVAILABLE = "09";

    // Error messages mapping
    private static final Map<String, String> ERROR_MESSAGES = new HashMap<>();

    static {
        ERROR_MESSAGES.put(DVC_SUCCESS, "Thành công không có lỗi");
        ERROR_MESSAGES.put(DVC_ERROR_SENDER_INVALID, "Mã đơn vị gửi đến không chính xác");
        ERROR_MESSAGES.put(DVC_ERROR_RECEIVER_INVALID, "Mã đơn vị nhận bản tin không chính xác");
        ERROR_MESSAGES.put(DVC_ERROR_MISSING_FUNCTION, "Không có mã chức năng như trên");
        ERROR_MESSAGES.put(DVC_ERROR_PROCEDURE_NOT_EXIST, "Thủ tục không tồn tại");
        ERROR_MESSAGES.put(DVC_ERROR_XML_VALIDATION, "Bản tin lỗi khi kiểm tra tính chính xác vui lòng xem mô tả để biết file XML lỗi tại đâu");
        ERROR_MESSAGES.put(DVC_ERROR_CLASSCODE_INVALID, "Lỗi xác định classcode không đúng quy định");
        ERROR_MESSAGES.put(DVC_ERROR_DUPLICATE_MESSAGE, "Bản tin có messageid đã gửi một lần");
        ERROR_MESSAGES.put(DVC_ERROR_XML_FORMAT, "Kiểm tra gói tin XML request lỗi định dạng vui lòng xem mô tả để xem chi tiết");
        ERROR_MESSAGES.put(DVC_ERROR_SYSTEM_UNAVAILABLE, "Lỗi hệ thống không xác định vui lòng liên hệ quản trị để kiểm tra");

        // Internal error messages
        ERROR_MESSAGES.put(INTERNAL_ERROR_INVALID_RESPONSE, "Phản hồi từ hệ thống DVC không hợp lệ");
        ERROR_MESSAGES.put(INTERNAL_ERROR_SYSTEM_ERROR, "Lỗi hệ thống nội bộ");
        ERROR_MESSAGES.put(INTERNAL_ERROR_UNSUPPORTED_ACTION, "Loại đồng bộ không được hỗ trợ");
    }

    /**
     * thành cng
     */
    public static boolean isSuccess(String errorCode) {
        return DVC_SUCCESS.equals(errorCode);
    }

    /**
     * check có phải do lỗi he thống
     */
    public static boolean isDvcError(String errorCode) {
        return errorCode != null &&
            !errorCode.equals(INTERNAL_ERROR_INVALID_RESPONSE) &&
            !errorCode.equals(INTERNAL_ERROR_SYSTEM_ERROR) &&
            !errorCode.equals(INTERNAL_ERROR_UNSUPPORTED_ACTION);
    }

    /**
     * Get error message by error code
     */
    public static String getErrorMessage(String errorCode) {
        return ERROR_MESSAGES.getOrDefault(errorCode, "Lỗi không xác định: " + errorCode);
    }

    /**
     * Các trường hợp sẽ retry
     */
    public static boolean isRetryableError(String errorCode) {
        return DVC_ERROR_SYSTEM_UNAVAILABLE.equals(errorCode) ||
            INTERNAL_ERROR_SYSTEM_ERROR.equals(errorCode);
    }

    /**
     *  các trường hợp sẽ không retry lại
     */
    public static boolean requiresUserAction(String errorCode) {
        return DVC_ERROR_SENDER_INVALID.equals(errorCode) ||
            DVC_ERROR_RECEIVER_INVALID.equals(errorCode) ||
            DVC_ERROR_MISSING_FUNCTION.equals(errorCode) ||
            DVC_ERROR_PROCEDURE_NOT_EXIST.equals(errorCode) ||
            DVC_ERROR_XML_VALIDATION.equals(errorCode) ||
            DVC_ERROR_CLASSCODE_INVALID.equals(errorCode) ||
            DVC_ERROR_XML_FORMAT.equals(errorCode);
    }

    private DvcErrorConstants() {
        // Utility class
    }
}
