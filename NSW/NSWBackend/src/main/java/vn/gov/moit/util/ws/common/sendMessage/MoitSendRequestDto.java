package vn.gov.moit.util.ws.common.sendMessage;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class MoitSendRequestDto implements Serializable {

    String type;
    String _function;
    UUID idHoSo;
    String maThuTuc;
    String noiDung;
    String licenseSignedBase64;     // dùng khi cấp phép hoặc điều chỉnh giấy phép: dữ liệu dạng base64 của file giấy phép đã có chữ ký
    String getXmlNotSend;
    String signedXml;
    String donViXuLy;
    String chuyenVienXuLy;
    UUID termsId;       // id của điều khoản cam kết muốn đồng bộ (dùng trong bản tin 105-01)
    String nswCode;
    String base64FileContent;
    String fileName;
}
