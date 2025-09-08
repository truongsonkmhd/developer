package vn.gov.moit.service.dto.custom.ws;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SubjectDto {

    private String documentType; // documentTypeCode

    private String type;

    private String function;

    private String reference;

    private String documentYear;

    private String preReference;

    private Instant sendDate;
}
