package vn.gov.moit.service.custom.ws.constant;

public interface ServiceMessageConstant {

    public final static String NSW_NAME = "NSW";

    public interface MsgType {
        public final static String TYPE_10 = "10";          // NSW gửi

        public final static String TYPE_12 = "12";          // NSW gửi yêu cầu chỉnh sửa hồ sơ (12-08: DN yêu cầu chỉnh sửa hồ sơ sau khi BCT xét duyệt hồ sơ)

        public final static String TYPE_15 = "15";          // NSW gửi yêu cầu rút hồ sơ (15-03: DN yêu cầu rút trước khi BCT xét duyệt hồ sơ | 15-12: NSW yêu cầu rút sau khi BCT xét duyệt hồ sơ)


        public final static String TYPE_11 = "11";          // BCT phản hồi hồ sơ (11-05: tiếp nhận hồ sơ | 11-06: từ chối hồ sơ | 11-07: yêu cầu chỉnh sửa)
        public final static String TYPE_14 = "14";          // BCT phản hồi yêu cầu sửa hồ sơ (14-09: đồng ý yêu cẩu sửa của DN | 14-10: từ chối yêu cầu sửa của DN)
        public final static String TYPE_16 = "16";          // BCT phàn hồi yêu cầu rút hồ sơ (16-13: đồng ý yêu cầu rút hồ sơ cu DN | 16-14: từ chối yêu cầu rút của DN)
        public final static String TYPE_18 = "18";          // BCT cấp giấy phép (18-15: cấp giấy phép | 18-16: điều chỉnh giấy phép)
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
}
