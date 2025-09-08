package vn.gov.moit.service.dto.custom.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.gov.moit.domain.enumeration.RequestEditStatusEnum;

import java.time.Instant;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RequestFilterDTO {

    private String documentName;
    private String documentCode;
    private RequestEditStatusEnum status;
    private String requestType;
    private Instant minDate;
    private Instant maxDate;

}
