package vn.gov.moit.service.dto.custom.request;

import jakarta.persistence.Lob;
import java.util.UUID;
import lombok.*;
import lombok.experimental.FieldDefaults;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@EqualsAndHashCode
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
/** class này ko dùng mapper (mapStruct) */
public class CreateUpdateSupportDocumentDto {

    UUID id; // Th sửa

    @Lob
    String fileBase64Content;

    String fileName;

    Boolean isMainSupportDoc = false;

    String reasonEdit; // Th sửa cần truyền lên để ghi lịch sử

    UUID documentId; // documentId

    UUID templateSupportDocumentId; // id để xác định tạo văn bản  tài liệu cho biểu mẫu nào
}
