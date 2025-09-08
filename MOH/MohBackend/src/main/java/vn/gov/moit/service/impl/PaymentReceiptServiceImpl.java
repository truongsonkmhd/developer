package vn.gov.moit.service.impl;

import org.springframework.stereotype.Service;
import vn.gov.moit.repository.PaymentReceiptRepository;
import vn.gov.moit.service.PaymentReceiptService;
import vn.gov.moit.service.dto.PaymentReceiptDto;
import vn.gov.moit.service.mapper.PaymentReceiptMapper;

import java.util.Optional;

@Service
public class PaymentReceiptServiceImpl implements PaymentReceiptService {

    private final PaymentReceiptRepository paymentReceiptRepository;
    private final PaymentReceiptMapper paymentReceiptMapper;

    public PaymentReceiptServiceImpl(PaymentReceiptRepository paymentReceiptRepository, PaymentReceiptMapper paymentReceiptMapper) {
        this.paymentReceiptRepository = paymentReceiptRepository;
        this.paymentReceiptMapper = paymentReceiptMapper;
    }

    @Override
    public Optional<PaymentReceiptDto> findByNswCode(String nswCode) {
        return paymentReceiptRepository.findByNswCode(nswCode).map(paymentReceiptMapper::toDto);
    }
}
