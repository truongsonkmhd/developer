package vn.gov.moit.util.ws.common.sendMessage;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class MoitSendResponseDto implements Serializable {

    Boolean isSuccess;
    String message;
    Object data;
}
