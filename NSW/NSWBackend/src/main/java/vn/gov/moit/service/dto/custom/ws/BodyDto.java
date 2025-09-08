package vn.gov.moit.service.dto.custom.ws;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BodyDto {

    @Valid
    private ContentDto content;

    private Object signature;
}
