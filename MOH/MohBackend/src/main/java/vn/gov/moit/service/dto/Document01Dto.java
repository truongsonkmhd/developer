package vn.gov.moit.service.dto;

import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.Value;
import vn.gov.moit.domain.documentDetail.Document01;
import vn.gov.moit.service.dto.custom.QualityIndicatorsDto;

/**
 * DTO for {@link Document01}
 */
@Value
@Getter
@Setter
@AllArgsConstructor
public class Document01Dto implements Serializable {

    Long id;
    String productAnnouncementNumber;
    String companyMail;
    String companyPhone;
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
