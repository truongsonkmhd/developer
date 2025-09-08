package vn.gov.moit.service.dto.custom.ws;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnvelopeDto {
    private HeaderDto header;

    @Valid
    private BodyDto body;

    private Object systemSignature;
}
