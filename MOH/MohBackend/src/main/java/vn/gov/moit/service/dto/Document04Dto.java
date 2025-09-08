package vn.gov.moit.service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.Value;
import vn.gov.moit.domain.documentDetail.Document04;

import java.io.Serializable;

/**
 * DTO for {@link Document04}
 */
@Value
@Getter
@Setter
@AllArgsConstructor
public class Document04Dto implements Serializable {

    Long id;

    DocumentDTO document;
}
