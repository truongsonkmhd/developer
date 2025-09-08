package vn.gov.moit.service.dto.custom.ws;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HeaderDto {
    private ReferenceDto reference;

    private FromDto from;

    private ToDto to;

    private SubjectDto subject;
}
