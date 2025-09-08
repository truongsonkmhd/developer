package vn.gov.moit.service.dto.custom.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.gov.moit.service.dto.ProcessDTO;
import vn.gov.moit.service.dto.StepDTO;
import vn.gov.moit.service.dto.StepInProcessDTO;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class StepInProcessDetailDTO {
    private ProcessDTO processDTO;
    private StepInProcessDTO stepInProcessDTO;
}
