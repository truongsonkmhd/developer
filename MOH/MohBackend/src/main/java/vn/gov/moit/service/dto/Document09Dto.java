package vn.gov.moit.service.dto;

import jakarta.validation.constraints.Size;
import lombok.Value;
import vn.gov.moit.service.dto.custom.QualityIndicatorsDto;

import java.io.Serializable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO for {@link vn.gov.moit.domain.documentDetail.Document09}
 */
@Value
public class Document09Dto implements Serializable {
    Long id;
    String productAnnouncementNumber;
    String certATTPNumber;
    String certATTPIssuedBy;
    Instant certATTPIssuedDate;
    String productName;
    String ingredients;
    List<QualityIndicatorsDto> qualityIndicators = new ArrayList<>();
    String productExpiryDate;
    @Size(max = 500)
    String packageInfo;
    @Size(max = 500)
    String productionAddress;
    String nationalTechnicalRegulations;
    String circularsOfMinistriesAndBranches;
    String localTechnicalStandards;
    String nationalStandard;
    String internationalStandards;
    String manufacturerStandards;
    DocumentDTO document;
}
