package vn.gov.moit.service.mapper.custom;

import org.mapstruct.*;
import vn.gov.moit.domain.Document;
import vn.gov.moit.domain.PaymentInfor;
import vn.gov.moit.service.dto.DocumentDTO;
import vn.gov.moit.service.dto.custom.PaymentInforDto;
import vn.gov.moit.service.mapper.EntityMapper;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface PaymentInforMapper extends EntityMapper<PaymentInforDto, PaymentInfor> {
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "toDocumentDtoId")
    PaymentInforDto toDto(PaymentInfor paymentInfor);

    @Named("toDocumentDtoId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    DocumentDTO toDto(Document e);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "toDocumentEntityId")
    PaymentInfor toEntity(PaymentInforDto invoiceDto);

    @Named("toDocumentEntityId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    Document toEntity(DocumentDTO dto);

    @Override
    default void partialUpdate(PaymentInfor entity, PaymentInforDto dto){
        this.customPartialUpdate(entity, dto);
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "document", source = "document", qualifiedByName = "toDocumentEntityId")
    void customPartialUpdate(@MappingTarget PaymentInfor entity, PaymentInforDto dto);
}
