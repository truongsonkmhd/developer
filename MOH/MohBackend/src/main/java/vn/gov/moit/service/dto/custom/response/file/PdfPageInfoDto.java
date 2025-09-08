package vn.gov.moit.service.dto.custom.response.file;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class PdfPageInfoDto {
    int pageNumber;
    float pageWidth;
    float pageHeight;
}
