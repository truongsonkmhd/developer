package vn.gov.moit.service.dto.custom.response.file;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder

public class PdfFileInfoDto {
    String base64Content;
    List<PdfPageInfoDto> pageInfoDtoList = new ArrayList<>();
}
