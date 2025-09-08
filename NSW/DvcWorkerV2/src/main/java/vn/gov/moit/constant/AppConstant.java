package vn.gov.moit.constant;

import java.text.SimpleDateFormat;

public interface AppConstant {
    public static final String MT = "MOIT";
    public static final String APP_NAME = "MOITWs";
    public static final String MESSAGE_SEPARATOR = "\\{}";
    public static final String VERSION_SEND_VERSION = "01";
    public static final String VERSION_RECEIVE_VERSION = "01";

    public final static int DateLength = 10;
    public final static String formatNSWDate = "yyyy-MM-dd";
    public final static String formatNSWDateTime = "yyyy-MM-dd HH:mm:ss";
    public final static String formatDateTime2 = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";
    public final static SimpleDateFormat formatterYear = new SimpleDateFormat("yyyy");
    public final static SimpleDateFormat formatterDateTime = new SimpleDateFormat(formatNSWDateTime);
    public final static SimpleDateFormat formatterDateTime2 = new SimpleDateFormat(formatDateTime2);

    public interface CDATA {
        public final static String START_TAG = "<![CDATA[";
        public final static String END_TAG = "]]>";
    }

    public interface ENVELOP_TAG_ENCODE {

        public static final String OPEN_TAG = "&amp;lt;Envelope&amp;gt;";
        public static final String CLOSE_TAG = "&amp;lt;/Envelope&amp;gt;";
    }

    public interface TAG_ENCODE {

        public final static String OPEN_TAG = "&amp;lt;";
        public static final String CLOSE_TAG = "&amp;gt;";
        public static final String UNKNOW_TAG = "";
        public static final String AND_TAG = "&amp;";
    }

    public interface TAG_NO_ENCODE {

        public final static String OPEN_TAG = "<";
        public static final String CLOSE_TAG = ">";
        public static final String AND_TAG = "&";
    }

    public interface NswInfo {
        public static final String OFFICE_CODE = "NSW";
        public static final String NAME = "NSW";
        public static final String IDENTITY = "NSW";
        public static final String COUNTRY_CODE = "VN";
        public static final String MINISTRY_CODE = "NSW";
        public static final String ORGANIZATION_CODE = "TCHQ";
        public static final String UNIT_CODE = "NSW";
    }

    public interface Moit {

        public final static String OFFICE_CODE = "BCT";
        public final static String NAME = "Bộ Công Thương";
        public final static String IDENTITY = "BCT";
        public final static String COUNTRY_CODE = "VN";
        public final static String MINISTRY_CODE = "MOIT";
        public final static String ORGANIZATION_CODE = "MOIT-06";
        public final static String UNIT_CODE = "MOIT-06";



        public interface DocumentType {
            public final static String BCT0600098 = "BCT0600098";
            public final static String BCT0600099 = "BCT0600099";
            public final static String BCT0600004 = "BCT0600004";


        }

        public interface MsgType {
            public final static String TYPE_10 = "10";          // NSW gửi

            public final static String TYPE_12 = "12";          // NSW gửi yêu cầu chỉnh sửa hồ sơ (12-08: DN yêu cầu chỉnh sửa hồ sơ sau khi BCT xét duyệt hồ sơ)

            public final static String TYPE_15 = "15";          // NSW gửi yêu cầu rút hồ sơ (15-03: DN yêu cầu rút trước khi BCT xét duyệt hồ sơ | 15-12: NSW yêu cầu rút sau khi BCT xét duyệt hồ sơ)


            public final static String TYPE_11 = "11";          // BCT phản hồi hồ sơ (11-05: tiếp nhận hồ sơ | 11-06: từ chối hồ sơ | 11-07: yêu cầu chỉnh sửa)
            public final static String TYPE_14 = "14";          // BCT phản hồi yêu cầu sửa hồ sơ (14-09: đồng ý yêu cẩu sửa của DN | 14-10: từ chối yêu cầu sửa của DN)
            public final static String TYPE_16 = "16";          // BCT phàn hồi yêu cầu rút hồ sơ (16-13: đồng ý yêu cầu rút hồ sơ cu DN | 16-14: từ chối yêu cầu rút của DN)
            public final static String TYPE_18 = "18";          // BCT cấp giấy phép (18-15: cấp giấy phép | 18-16: điều chỉnh giấy phép)


            public final static String TYPE_100 = "100";        // Đồng Bộ Danh mục Tỉnh Thành
            public final static String TYPE_101 = "101";        // Đồng bộ Danh mục Quận Huyện
            public final static String TYPE_102 = "102";        // Đồng bộ Danh mục Phường Xã
            public final static String TYPE_103 = "103";        // Đồng bộ Danh mục Quốc Gia
            public final static String TYPE_104 = "104";        // Đồng bộ Danh mục Tiền Chất
            public final static String TYPE_105 = "105";        // Đồng bộ Thông tin Điều Khoản Cam Kết
        }

        public interface MsgFunction {
            public final static String FUNCTION_01 = "01";      // 10-01: DN gửi mới hồ sơ
            public final static String FUNCTION_02 = "02";      // 10-02: DN gửi sửa hồ sơ (khi chưa tiếp nhận)
            public final static String FUNCTION_04 = "04";      // 10-04: DN gửi sủa hồ sơ theo yêu cầu của BCT

            public final static String FUNCTION_08 = "08";      // 12-08: DN gửi yêu cầu chỉnh sửa hồ sơ sau khi BCT xét duyệt hồ sơ

            public final static String FUNCTION_03 = "03";      // 15-03: DN gửi yêu cầu rút trước khi BCT xét duyệt hồ sơ
            public final static String FUNCTION_12 = "12";      // 15-12: DN gửi yêu cầu rút sau khi BCT xét duyệt hồ sơ

            public final static String FUNCTION_05 = "05";      // 11-05: BCT tiếp nhận hồ sơ
            public final static String FUNCTION_06 = "06";      // 11-06: BCT từ chối hồ sơ
            public final static String FUNCTION_07 = "07";      // 11-07: BCT yêu cầu chỉnh sửa hồ sơ
            public final static String FUNCTION_17 = "17";      // 11-17: BCT thu hồi giấy phép

            public final static String FUNCTION_09 = "09";      // 14-09: BCT đồng ý yêu cầu sửa hồ sơ của DN
            public final static String FUNCTION_10 = "10";      // 14-10: BCT từ chối yêu cầu sửa hồ sơ của DN


            public final static String FUNCTION_13 = "13";      // 16-13: BCT đồng ý yêu cầu rút hồ sơ của DN
            public final static String FUNCTION_14 = "14";      // 16-14: BCT từ chối yêu cầu rút hồ sơ của DN

            public final static String FUNCTION_15 = "15";      // 18-15: BCT cấp giấy phép
            public final static String FUNCTION_16 = "16";      // 18-16: BCT điều chỉnh giấy phép

            public final static String RESPONSE_SUCCESS_FUNCTION = "99";
            public final static String RESPONSE_ERROR_FUNCTION = "00";

        }

        public interface ValidateError {
            public final static String NODE_NOT_FOUND_CODE = "00";
            public final static String NODE_NOT_FOUND_NAME = "Node không tồn tại!";

            public final static String FUNC_TYPE_NOT_DEFINE_CODE = "01";
            public final static String FUNC_TYPE_NOT_DEFINE_NAME = "MessageType và MessageFunction chưa được định nghĩa!";

            public final static String DOCUMENT_TYPE_NOT_DEFINE_CODE = "02";
            public final static String DOCUMENT_TYPE_NOT_DEFINE_NAME = "DocumentType chưa được định nghĩa!";

            public final static String DOCUMENT_NOT_FOUND_CODE = "03";
            public final static String DOCUMENT_NOT_FOUND_NAME = "Hồ Sơ không tồn tại!";

            public final static String CATALOG_NOTFOUND_ERROR_CODE = "04";
            public final static String CATALOG_NOTFOUND_ERROR_CODE_NAME = "Lỗi dữ liệu danh mục!";

            public final static String EXECUTE_FAIL_CODE = "05";
            public final static String EXECUTE_FAIL_NAME = "Xử lý thất bại!";

            public final static String SYSTEM_ERROR_CODE = "06";
            public final static String SYSTEM_ERROR_NAME = "Lỗi hệ thống!";

            public static final String ERR00_CODE = "ERR00_CODE";
            public static final String ERR01_CODE = "ERR01_CODE";
            public static final String ERR02_CODE = "ERR02_CODE";
            public static final String ERR03_CODE = "ERR03_CODE";
            public static final String ERR04_CODE = "ERR04_CODE";
            public static final String ERR05_CODE = "ERR05_CODE";
            public static final String ERR06_CODE = "ERR06_CODE";

            public static final String ERR00 = "Bản tin không hợp lệ";
            public static final String ERR01 = "Thủ tục chưa được định nghĩa";
            public static final String ERR02 = "Phân tích xml bị lỗi";
            public static final String ERR03 = "Lỗi phân tích xml: không lấy được thủ tục từ xml";
            public static final String ERR04 = "Message Type: Không tồn tại ";
            public static final String ERR05 = "Nội dung bản tin không có dữ liệu, hoặc không hợp lệ.";
        }
    }


    public interface ResponseConstant{
        public static final boolean SUCCESS = true;
        public static final boolean FAILED = false;

        public interface StatusCode {
            public static final int SUCCESS = 200;
            public static final int SYSTEM_ERROR = 500;
            public static final int ERROR_DATA_IN_USE = 600;        // dữ liệu đang sử dụng
            public static final int NOTFOUND_ERROR = 404;
            public static final int BAD_REQUEST = 400;
        }

        public interface MessageConstant {

            public interface ErrorMessage {
                public static final String CREATE_FAIL = "Thêm mới thất bại";
                public static final String UPDATE_FAIL = "Cập nhật thất bại";
                public static final String DELETE_FAIL = "Thực hiện xóa thất bại";
                public static final String LOAD_FAIL = "Tải dữ liệu thất bại";
                public static final String EXIST_ID = "Đã tồn tại Id";
                public static final String MISSING_PARAMETER = "Thiếu tham số";
                public static final String DID_NOT_EXIST = "Không tồn tại dữ liệu";
                public static final String MISSING_INFORMATION = "Thiếu thông tin";
                public static final String MATCHING_FAIL = "Thông tin không trùng khớp";
                public static final String USERNAME_NOT_FOUND = "Tài khoản không tồn tại";
                public static final String DATA_IN_USE = "Dữ liệu đang được sử dụng";
            }

            public interface SuccessMessage {
                public static final String PROCESS = "Xử lý thành công";
                public static final String CREATED = "Thêm mới thành công";
                public static final String UPDATED = "Cập nhật thành công";
                public static final String DELETED = "Đã thực hiện xóa thành công";
                public static final String LOADED = "Tải dữ liệu thành công";
            }
        }
    }

    public interface ExceptionConstant {

        public interface ExceptionMessage{
            public static final String DATA_IS_NOT_DEFINE = "Data is not define!";                                  // Dữ liệu chưa được định nghĩa
            public static final String DATA_IN_OPTIONAL_NOT_FOUND = "Data not found!";                                // không có dữ liệu
            public static final String USER_NOT_PERMIT_IN_PROCESS_STEPDOC = "User not permit process StepDoc!";     // User ko có quyền thao tác trong bước hồ sơ
            public static final String USER_NOT_PERMIT_IN_PROCESSDOC = "User not permit ProcessDoc";                   // User ko có quyền trong quy trình
            public static final String USER_NOT_PERMIT_IN_USER_GROUP = "User is not in the user group!";            // User ko có quyền thao tác trong bước hồ sơ
            public static final String PROCESSING_STEPDOC_NOT_FOUND = "Processing StepDoc is not found!";           // Không tồn tại bước đang xử lý
            public static final String ASSIGN_STEPDOC_IS_NOT_CORRECT = "Assign StepDoc is not correct!";             // Bước muốn chuyển tiếp không đúng
            public static final String USER_IN_ASSIGN_STEPDOC_IS_NOT_CORRECT = "User in AssignStepDoc is not correct!"; // User ở bước chuyển tiếp không đúng
            public static final String SYNC_DATA_TO_NSW_FAIL = "Sync data to nsw fail!";                       // đồng bộ dữ liệu sang NSW faild
            public static final String DATA_ALREADY_EXISTS = "Data already exists!. Create fail!";              // dữu liệu đã tồn tại
            public static final String USER_NOT_PERMIT_ACCEPT_NSW_REQUEST_EDIT = "User not permit accept NSW request edit!";    // người dùng ko có quyền đồng ý yêu cẩu sửa đổi bổ sung của NSW
            public static final String MUST_NOT_BE_NULL_OR_EMPTY = "data must not be null or empty!";                         // dữ liệu ko được để trống
        }

        public interface WebServiceExceptionMessage {
            public static final String NOT_VALID = "Not valid";

            public static final String UPDATE_FAILED = "Update failed";

            public static final String PAYMENT_FAILED = "Pay failed";


        }
    }

}
