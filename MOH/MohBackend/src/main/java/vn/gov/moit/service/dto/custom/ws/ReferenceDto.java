package vn.gov.moit.service.dto.custom.ws;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReferenceDto {

    private String version;

    private UUID messageId;
}
