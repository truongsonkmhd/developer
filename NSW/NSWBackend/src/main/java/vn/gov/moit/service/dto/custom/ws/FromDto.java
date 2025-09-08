package vn.gov.moit.service.dto.custom.ws;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FromDto {

    private String name;

    private String identity;

    private String countryCode;

    private String ministryCode;

    private String organizationCode;
}
