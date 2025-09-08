package vn.gov.moit.service.dto;

import java.io.Serializable;
import java.time.Instant;

public class AdvertisingProductsDto implements Serializable {
    String productName;
    String cerCodeOfProdDeclaration;
    Instant cerDateOfProdDeclaration;

    public AdvertisingProductsDto() {
    }

    public AdvertisingProductsDto(String productName, String cerCodeOfProdDeclaration, Instant cerDateOfProdDeclaration) {
        this.productName = productName;
        this.cerCodeOfProdDeclaration = cerCodeOfProdDeclaration;
        this.cerDateOfProdDeclaration = cerDateOfProdDeclaration;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getCerCodeOfProdDeclaration() {
        return cerCodeOfProdDeclaration;
    }

    public void setCerCodeOfProdDeclaration(String cerCodeOfProdDeclaration) {
        this.cerCodeOfProdDeclaration = cerCodeOfProdDeclaration;
    }

    public Instant getCerDateOfProdDeclaration() {
        return cerDateOfProdDeclaration;
    }

    public void setCerDateOfProdDeclaration(Instant cerDateOfProdDeclaration) {
        this.cerDateOfProdDeclaration = cerDateOfProdDeclaration;
    }
}
