package vn.gov.moit.web.rest.errors;

public class CatalogNotFoundException extends RuntimeException{

    public CatalogNotFoundException() {
        super("Dữ liệu Danh mục không tồn tại!");
    }
}
