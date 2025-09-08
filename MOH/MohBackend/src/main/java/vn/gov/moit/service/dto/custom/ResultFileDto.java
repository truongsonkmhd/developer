package vn.gov.moit.service.dto.custom;

import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ResultFileDto implements Serializable {

    String fileName;

    String code;

    String base64FileContent;
}
