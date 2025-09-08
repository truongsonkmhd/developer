package vn.gov.moit.util.exception;

import vn.gov.moit.service.dto.custom.ws.EnvelopeDto;

public class WSRuntimeException extends RuntimeException{

    private EnvelopeDto envelopeDto;

    public WSRuntimeException(String message, EnvelopeDto envelopeDto) {
        super(message);
        this.envelopeDto = envelopeDto;
    }

    public EnvelopeDto getEnvelopeDto() {
        return envelopeDto;
    }
}
