package vn.gov.moit.service.mapper;

import org.mapstruct.Mapper;
import vn.gov.moit.domain.PaymentReceipt;
import vn.gov.moit.service.dto.PaymentReceiptDto;

@Mapper(componentModel = "spring")
public interface PaymentReceiptMapper extends EntityMapper<PaymentReceiptDto, PaymentReceipt> {

    PaymentReceiptDto toDto(PaymentReceipt s);

}
