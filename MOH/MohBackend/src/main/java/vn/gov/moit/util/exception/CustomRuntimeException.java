package vn.gov.moit.util.exception;

import lombok.Getter;

public class CustomRuntimeException extends RuntimeException{

    @Getter
    private String code;

    private String message;

    public CustomRuntimeException(String code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public void setCode(String code) {
        this.code = code;
    }

    @Override
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }


}
