package vn.gov.moit.util.mail.tempalte;

public class EmailTemplates {

    public static final String EMAIL_HEADER =
        "<!DOCTYPE html>" +
            "<html>" +
            "<head>" +
            "    <title>Thông báo hết hạn hồ sơ</title>" +
            "    <style>" +
            "        body { font-family: Arial, sans-serif; }" +
            "        .content { margin: 20px; padding: 20px; border: 1px solid #cccccc; }" +
            "        .header { font-size: 20px; font-weight: bold; }" +
            "        .footer { margin-top: 20px; font-size: 12px; }" +
            "    </style>" +
            "</head>" +
            "<body>" +
            "    <div class=\"content\">" +
            "        <div class=\"header\">Thông báo hết hạn hồ sơ</div>";

    public static final String EMAIL_FOOTER =
        "        <p>Trân trọng,</p>" +
            "        <p>Đội ngũ quản lý.</p>" +
            "        <div class=\"footer\">" +
            "            <p>Trân trọng thông báo.</p>" +
            "        </div>" +
            "    </div>" +
            "</body>" +
            "</html>";

    public static final String HOSO_ITEM_TEMPLATE =
        "<li><strong>{tenHoSo}</strong>: Hết hạn vào ngày <strong>{ngayHetHan}</strong>. "
            + "Link hồ sơ cần xử lý: <a href=\"http://192.168.100.7:8111/ho-so/can-xu-ly/{id}\">Link hồ sơ</a></li>";

    public static final String EMAIL_BODY_TEMPLATE =
        "        <p>Xin chào {tenNguoiNhan},</p>" +
            "        <p>Trong ngày hôm nay có một số hồ sơ đến hạn trả kết quả:</p>" +
            "        <ul>{hosoList}</ul>" +
            "        <p>Vui lòng kiểm tra và thực hiện các hành động cần thiết.</p>";
}
