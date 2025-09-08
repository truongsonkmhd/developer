package vn.gov.moit.service.dto.custom;

import java.util.UUID;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class DocumentResultDto {

    UUID idInFileServer;
    String link;
    String note;
    String code;
}
