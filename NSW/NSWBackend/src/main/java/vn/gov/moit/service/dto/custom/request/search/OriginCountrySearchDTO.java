package vn.gov.moit.service.dto.custom.request.search;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OriginCountrySearchDTO implements Serializable {

    UUID id;

    @Schema(description = "số thứ tự (1, 2, 2)")
    Integer stt;

    String name;

    String code;
}
