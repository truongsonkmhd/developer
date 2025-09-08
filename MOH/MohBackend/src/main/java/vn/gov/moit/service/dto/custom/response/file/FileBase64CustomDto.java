package vn.gov.moit.service.dto.custom.response.file;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import java.util.UUID;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class FileBase64CustomDto {

    @Schema(description = "id của object tương ứng (có thể là IdInFileServer, có thể là id của SupportDocument tùy từng TH)")
    UUID id;

    @Schema(description = "dữ liệu của file dạng base64")
    @Lob
    String base64Content;
}
