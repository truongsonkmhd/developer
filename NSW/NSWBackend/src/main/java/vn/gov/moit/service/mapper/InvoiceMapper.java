package vn.gov.moit.service.mapper;

import org.mapstruct.*;
import vn.gov.moit.domain.Invoice;
import vn.gov.moit.domain.PaymentInfor;
import vn.gov.moit.service.dto.InvoiceDto;
import vn.gov.moit.service.dto.custom.PaymentInforDto;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface InvoiceMapper extends EntityMapper<InvoiceDto, Invoice> {

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "paymentInfor", source = "paymentInfor", qualifiedByName = "toPaymentInforDtoId")
    InvoiceDto toDto(Invoice invoice);

    @Named("toPaymentInforDtoId")
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", ignore = true)
    PaymentInforDto toDto(PaymentInfor e);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "paymentInfor", source = "paymentInfor", qualifiedByName = "toPaymentInforEntityId")
    Invoice toEntity(InvoiceDto invoiceDto);

    @Named("toPaymentInforEntityId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    PaymentInfor toEntity(PaymentInforDto dto);

    @Override
    default void partialUpdate(Invoice entity, InvoiceDto dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "paymentInfor", source = "paymentInfor", qualifiedByName = "toPaymentInforEntityId")
    void customPartialUpdate(@MappingTarget Invoice entity, InvoiceDto dto);
}
