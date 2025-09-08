package vn.gov.moit.service;

import vn.gov.moit.service.dto.PaymentReceiptDto;

import java.util.Optional;

public interface PaymentReceiptService {
    Optional<PaymentReceiptDto> findByNswCode(String nswCode);
}
