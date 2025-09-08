package vn.gov.moit.service.dto.custom;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Set;

/**
 * DTO for {@link vn.gov.moit.domain.Document03}
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Document03Dto implements Serializable {
    private Long id;
    private String advertisingMedia;
    private String nameDocuments;
    private Set<AdvertisingProductsDto> advertisingProducts;
}
