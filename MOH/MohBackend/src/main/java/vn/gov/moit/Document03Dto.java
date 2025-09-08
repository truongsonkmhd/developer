package vn.gov.moit;

import lombok.Value;
import vn.gov.moit.service.dto.AdvertisingProductsDto;
import vn.gov.moit.service.dto.DocumentDTO;

import java.io.Serializable;
import java.util.Set;

/**
 * DTO for {@link vn.gov.moit.domain.documentDetail.Document03}
 */
@Value
public class Document03Dto implements Serializable {
    DocumentDTO document;
    Long id;
    String advertisingMedia;
    String nameDocuments;
    Set<AdvertisingProductsDto> advertisingProducts;
}
