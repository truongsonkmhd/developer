package vn.gov.moit.service.dto.custom;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdvertisingProductsDto implements Serializable {
    private String productName;
    private String cerCodeOfProdDeclaration;
    private Instant cerDateOfProdDeclaration;
}
