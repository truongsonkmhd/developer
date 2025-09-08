package vn.gov.moit.service.dto.custom;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
public class ResultFileDto implements Serializable {

    String fileName;

    String code;

    String base64FileContent;
}
