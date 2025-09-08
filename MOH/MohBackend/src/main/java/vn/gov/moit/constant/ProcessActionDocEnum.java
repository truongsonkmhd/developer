package vn.gov.moit.constant;

public enum ProcessActionDocEnum {


    // NSW \\
    WAIT_FOR_APPROVE("", ""),                   // chờ duyệt                (có trong DM NswStatus)
    WITHDRAW_DOC("", ""),                       // đã rút hồ sơ                (có trong DM NswStatus)

    NSW_REQUESTING_WITHDRAW("", ""),              // nsw đang yêu cầu rút hồ sơ     (có trong DM NswStatus)
    NSW_REQUESTING_EDIT("", ""),                // nsw đang yêu cầu chỉnh sửa       (có trong DM NswStatus)

    REFUSE_NSW_DOC("11", "06"),                 // từ chối                          (có trong DM NswStatus)
    REQUEST_EDIT_NSW_DOC("11", "07"),           // yêu cầu sửa đổi bổ sung          (có trong DM NswStatus)
    RECEIVE_NSW_DOC("11", "05"),                // tiếp nhận hồ sơ                  (có trong DM NswStatus)
    LICENSING_NSW_DOC("18", "15"  ),            // cấp giấy phép                   (có trong DM NswStatus)
    EDIT_LICENSE_NSW_DOC("18", "16"),           // chỉnh sửa giấy phép             (có trong DM NswStatus)          // lấy danh sách có thể xử lí ở bước cuối luồng điều chỉnh hàng loạt
    RETRIEVE_LICENSE_NSW_DOC("11", "17"),       // thu hồi giấy phép               (có trong DM NswStatus)          // lấy danh sách có thể xử lí ở bước cuối luồng thu hồi hàng loạt

    ACCEPT_REQUEST_EDIT("14", "09"),            // BCT đồng ý yêu cẩu sửa hồ sơ
    REFUSE_REQUEST_EDIT("14", "10"),            // BCT từ chối yêu cẩu sửa hồ sơ
    ASSIGN_REQUEST_EDIT("", ""),                // nội bộ (Chuyển tiếp xử lý yêu cầu sử đổi bổ sung hồ sơ)

    ACCEPT_REQUEST_WITHDRAW("16", "13"),          // BCT đồng ý yêu cầu rút hồ sơ
    REFUSE_REQUEST_WITHDRAW("16", "14"),          // BCT từ chối yêu cầu rút hồ sơ
    ASSIGN_REQUEST_WITHDRAW("", ""),            // nội bộ (Chuyển tiếp xử lý yêu cầu xin rút hồ sơ)

    REQUEST_EDIT_LICENSE_NSW_DOC("", ""),       // gửi yêu cầu chỉnh sửa giấy phép
    REQUEST_RETRIEVE_LICENSE_NSW_DOC("", ""),   //gửi yêu cầu thu hồi giấy phép

    SYNC_DRUGPRECURSOR_NSW_DOC("104", "01"),        // gửi đồng bộ thông tin danh mục tiền chất
    SYNC_TERMS_NWS_DOC("105", "01"),            // gửi đồng bộ thông tin điều khoản cam kết

    ACCEPT_PAYMENT_RESULT_NSW_DOC("chưa định nghĩa", "chưa định nghĩa"),                // BCT đồng ý với kêt quả thanh toán của doanh nghiệp
    REFUSE_PAYMENT_RESULT_NSW_DOC("chưa định nghĩa", "chưa định nghĩa"),                // BCT từ chối kết quả thanh toán của doanh nghiệp

    SEND_RESULT_NSW_DOC("chưa định nghĩa", "chưa định nghĩa"),                          // BCT gửi kết quả
    REMEDY_REQUEST("chưa định nghĩa", "chưa định nghĩa"),
    REPORT_FIX("", ""),

    // Nội Bộ \\
    REFUSE("", ""),                         // từ chối         (có trong DM Status)
    GIVEBACK("", ""),                       // trả lại         (có trong DM Status)
    ACCEPT("", ""),                         // đồng ý           (có trong DM Status)
    APPROVE("", ""),                        // phê duyệt    	(có trong DM Status)
    ASSIGNMENT("", ""),                     // phân công        (có trong DM Status)
    SIGNATURE("", ""),                      // Ký số            (có trong DM Status)
    CONSULT("", ""),                        // xin ý kến        (có trong DM Status)
    PREPARE_LICENSE("",""),                 // soạn gấy phép
    PREPARE_LICENSE_AND_SEND("", ""),       // soạn giấy phép và gửi
    PREPARE_LICENSE_AND_SEND_AND_APPROVE("", ""),       // soạn giấy phép, gửi và phê duyệt
    SEND_CV_C04("", ""),                    // xuất công văn gửi C04(BCA)
    UPDATE_RESULT_C04("", ""),              // nhập kết quả của C04(BCA)
    GIVE_BACK_REQUEST("", ""),              // gửi phiếu trình
    RECALL_DOC("", ""),                     // thu hồi ( bước )
    APPRAISE_DOC("", ""),                   // thẩm định hồ sơ ( ĐẠT hay KHÔNG ĐẠT )
    APPROVE_APPRAISE_DOC("", ""),           // phê duyệt kết quả thẩm xét
    SHARE_DOC("", "");                      // chia sẻ hồ sơ


    private final String msgType;
    private final String msgFunction;

    ProcessActionDocEnum(String msgType, String msgFunction) {
        this.msgType = msgType;
        this.msgFunction = msgFunction;
    }

    public String getMsgType() {
        return msgType;
    }

    public String getMsgFunction() {
        return msgFunction;
    }
}
