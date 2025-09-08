package vn.gov.moit.service.dto.custom.response.reactive;

import java.util.List;
import java.util.UUID;
import lombok.*;
import lombok.experimental.FieldDefaults;
import vn.gov.moit.service.dto.custom.response.file.FileBase64CustomDto;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@Builder
public class SupportDocumentPdfReactiveResDto {

    UUID documentId;
    List<FileBase64CustomDto> supportDocumentPdfList;
}
