package vn.gov.moit.service.dto.custom.request.ws;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RequestUpdateDto implements Serializable {

    private String nswCode;

    private String base64FileContent;

    private String fileName;

    private String reason;
}
