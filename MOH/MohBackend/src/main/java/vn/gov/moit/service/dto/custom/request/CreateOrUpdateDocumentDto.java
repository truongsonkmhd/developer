package vn.gov.moit.service.dto.custom.request;

import lombok.*;
import lombok.experimental.FieldNameConstants;
import vn.gov.moit.domain.DocumentBorderGate;
import vn.gov.moit.domain.DocumentDrugPrecursor;
import vn.gov.moit.service.dto.DocumentBorderGateDTO;
import vn.gov.moit.service.dto.DocumentCustomFormalityDTO;
import vn.gov.moit.service.dto.DocumentDrugPrecursorDTO;
import vn.gov.moit.service.dto.DocumentVehicleDTO;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@ToString
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
@FieldNameConstants
public class CreateOrUpdateDocumentDto {

    private UUID id;
    private String purpose;
    private Instant imExportStartDate;
    private Instant imExportEndDate;
    private Integer imExportNumberOfTimes;
    private List<DocumentVehicleDTO> documentVehicleDTOList;
    private List<DocumentDrugPrecursorDTO> documentDrugPrecursorDTOList;
}
