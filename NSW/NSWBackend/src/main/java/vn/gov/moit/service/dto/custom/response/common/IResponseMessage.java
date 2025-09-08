package vn.gov.moit.service.dto.custom.response.common;

public interface IResponseMessage {
    boolean status = true;
    int statusCode = 200;
    String message = "";
    Object data = new Object();
}
