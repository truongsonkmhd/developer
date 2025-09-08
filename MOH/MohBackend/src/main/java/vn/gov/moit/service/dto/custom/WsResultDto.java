package vn.gov.moit.service.dto.custom;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class WsResultDto {

    private String nswStatusCode;

    private Object data;
}
