package vn.gov.moit.service.dto.custom.ws;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseDto {

    @Valid
    private PayloadDto responsePayload;
}
