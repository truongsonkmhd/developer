package vn.gov.moit.service.dto.custom.request.ws;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class WsProcessDocumentDto implements Serializable {

    UUID documentId;
    String msgType;
    String msgFunction;

    // lý do
    String reason;
    // thời gian thực hiện
    Instant date;

    // TH sửa hồ sơ sẽ truyền dữ liệu này \\
    WsDocumentDto wsDocumentDto;
}
