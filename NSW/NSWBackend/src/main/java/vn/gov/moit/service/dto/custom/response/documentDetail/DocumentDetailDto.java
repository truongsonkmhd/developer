package vn.gov.moit.service.dto.custom.response.documentDetail;

import lombok.*;
import lombok.experimental.FieldDefaults;
import vn.gov.moit.service.dto.custom.DocumentProcessorDto;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DocumentDetailDto {
    Object detailData;
    DocumentProcessorDto document;
}
