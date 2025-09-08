package vn.gov.moit.web.rest.custom;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.gov.moit.service.PaymentReceiptService;
import vn.gov.moit.service.dto.PaymentReceiptDto;
import vn.gov.moit.service.dto.custom.response.common.ErrorResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.IResponseMessage;
import vn.gov.moit.service.dto.custom.response.common.SuccessResponseMessage;

import java.util.Optional;

@RestController
@RequestMapping("/api/payment-receipt")
public class PaymentReceiptController {

    private final PaymentReceiptService paymentReceiptService;

    public PaymentReceiptController(PaymentReceiptService paymentReceiptService) {
        this.paymentReceiptService = paymentReceiptService;
    }

    @GetMapping("/{nswCode}")
    public ResponseEntity<IResponseMessage> getPaymentReceiptByNswCode(@PathVariable("nswCode") String nswCode) {
        Optional<PaymentReceiptDto>  receiptDto = paymentReceiptService.findByNswCode(nswCode);
        return ResponseEntity.ok().body(receiptDto.isPresent() ? SuccessResponseMessage.LoadedSuccess(receiptDto.orElse(null)) : ErrorResponseMessage.ItemNotFound());
    }

}
