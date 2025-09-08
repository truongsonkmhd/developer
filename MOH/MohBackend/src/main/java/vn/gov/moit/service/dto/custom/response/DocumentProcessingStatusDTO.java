package vn.gov.moit.service.dto.custom.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.gov.moit.domain.ProcessDoc;
import vn.gov.moit.domain.StepDoc;
import vn.gov.moit.domain.Document;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.StepDTO;
import vn.gov.moit.service.dto.StepDocDTO;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DocumentProcessingStatusDTO {
    private Document document;
    private ProcessDoc processDoc;
    private StepDoc stepDoc;
}
