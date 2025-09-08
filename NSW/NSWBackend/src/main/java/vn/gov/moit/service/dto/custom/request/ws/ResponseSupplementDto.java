package vn.gov.moit.service.dto.custom.request.ws;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResponseSupplementDto implements Serializable {
    Boolean isSuccess;
    String message;
    Object data;
}
